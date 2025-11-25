package core.context;

import java.lang.reflect.Field;
import java.util.*;

import core.annotations.Autowired;

public class BeanDependencySorter {
    private final Map<String, BeanDefinition> beanDefinitionMap;

    public BeanDependencySorter(Map<String, BeanDefinition> beanDefinitionMap) {
        this.beanDefinitionMap = beanDefinitionMap;
    }

    /**
     * Топологическая сортировка бинов по зависимостям (Kahn's algorithm)
     * Бины без зависимостей идут первыми, затем бины которые их используют
     */
    public List<String> sortByDependencies() {
        Map<String, Set<String>> dependencyGraph = buildDependencyGraph();
        Map<String, Integer> inDegree = calculateInDegrees(dependencyGraph);
        
        return performTopologicalSort(dependencyGraph, inDegree);
    }

    private Map<String, Set<String>> buildDependencyGraph() {
        Map<String, Set<String>> dependencyGraph = new HashMap<>();
        
        // Инициализация графа (node -> nodes которые от него зависят)
        for (String beanName : beanDefinitionMap.keySet()) {
            dependencyGraph.put(beanName, new HashSet<>());
        }

        // Построение графа зависимостей
        for (String beanName : beanDefinitionMap.keySet()) {
            BeanDefinition def = beanDefinitionMap.get(beanName);
            Object bean = def.getBeanInstance();

            // Проходим по полям с @Autowired
            for (Field field : bean.getClass().getDeclaredFields()) {
                if (field.isAnnotationPresent(Autowired.class)) {
                    Class<?> fieldType = field.getType();
                    
                    // Ищем бин этого типа
                    for (String otherBeanName : beanDefinitionMap.keySet()) {
                        BeanDefinition otherDef = beanDefinitionMap.get(otherBeanName);
                        if (fieldType.isAssignableFrom(otherDef.getBeanClass())) {
                            // ✓ ПРАВИЛЬНО: otherBeanName ДОЛЖЕН быть инициализирован ДО beanName
                            // Добавляем ребро: otherBeanName -> beanName (beanName зависит от otherBeanName)
                            dependencyGraph.get(otherBeanName).add(beanName);
                            break;
                        }
                    }
                }
            }
        }

        return dependencyGraph;
    }

    private Map<String, Integer> calculateInDegrees(Map<String, Set<String>> dependencyGraph) {
        Map<String, Integer> inDegree = new HashMap<>();
        
        // Инициализируем все в 0
        for (String beanName : beanDefinitionMap.keySet()) {
            inDegree.put(beanName, 0);
        }

        // Увеличиваем inDegree для каждого зависимого
        for (Set<String> dependents : dependencyGraph.values()) {
            for (String dependent : dependents) {
                inDegree.put(dependent, inDegree.get(dependent) + 1);
            }
        }

        return inDegree;
    }

    private List<String> performTopologicalSort(
            Map<String, Set<String>> dependencyGraph,
            Map<String, Integer> inDegree) {
        
        Queue<String> queue = new LinkedList<>();
        
        // Добавляем все бины без входящих ребер (без зависимостей)
        for (String beanName : inDegree.keySet()) {
            if (inDegree.get(beanName) == 0) {
                queue.add(beanName);
            }
        }

        List<String> sortedBeans = new ArrayList<>();
        while (!queue.isEmpty()) {
            String beanName = queue.poll();
            sortedBeans.add(beanName);

            // Обновляем зависимые бины
            for (String dependentBeanName : dependencyGraph.get(beanName)) {
                inDegree.put(dependentBeanName, inDegree.get(dependentBeanName) - 1);
                if (inDegree.get(dependentBeanName) == 0) {
                    queue.add(dependentBeanName);
                }
            }
        }

        if (sortedBeans.size() != beanDefinitionMap.size()) {
            throw new RuntimeException("Circular dependency detected in beans!");
        }

        return sortedBeans;
    }
}
