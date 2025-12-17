package core.context;

import core.annotations.Autowired;

import java.lang.reflect.Field;
import java.util.*;

public class BeanDependencySorter {

    private final Map<String, BeanDefinition> beanDefinitionMap;

    public BeanDependencySorter(Map<String, BeanDefinition> beanDefinitionMap) {
        this.beanDefinitionMap = beanDefinitionMap;
    }

    public List<String> sortByDependencies() {
        Map<String, Set<String>> graph = buildDependencyGraph();
        return topologicalSort(graph);
    }

    private Map<String, Set<String>> buildDependencyGraph() {
        Map<String, Set<String>> graph = new HashMap<>();

        for (Map.Entry<String, BeanDefinition> entry : beanDefinitionMap.entrySet()) {
            String beanName = entry.getKey();
            Class<?> beanClass = entry.getValue().getBeanClass();

            graph.putIfAbsent(beanName, new HashSet<>());

            for (Field field : beanClass.getDeclaredFields()) {
                if (field.isAnnotationPresent(Autowired.class)) {
                    String dependencyBeanName = resolveBeanName(field.getType());
                    graph.get(beanName).add(dependencyBeanName);
                }
            }
        }
        return graph;
    }

    private String resolveBeanName(Class<?> type) {
        return beanDefinitionMap.entrySet().stream()
                .filter(e -> type.isAssignableFrom(e.getValue().getBeanClass()))
                .map(Map.Entry::getKey)
                .findFirst()
                .orElseThrow(() ->
                        new RuntimeException("Unsatisfied dependency: " + type)
                );
    }

    private List<String> topologicalSort(Map<String, Set<String>> graph) {
        List<String> result = new ArrayList<>();
        Set<String> visited = new HashSet<>();
        Set<String> visiting = new HashSet<>();

        for (String node : graph.keySet()) {
            dfs(node, graph, visited, visiting, result);
        }
        return result;
    }

    private void dfs(
            String node,
            Map<String, Set<String>> graph,
            Set<String> visited,
            Set<String> visiting,
            List<String> result
    ) {
        if (visited.contains(node))
            return;

        if (visiting.contains(node))
            throw new RuntimeException("Circular dependency detected at " + node);

        visiting.add(node);

        for (String dep : graph.getOrDefault(node, Set.of())) {
            dfs(dep, graph, visited, visiting, result);
        }

        visiting.remove(node);
        visited.add(node);
        result.add(node);
    }
}
