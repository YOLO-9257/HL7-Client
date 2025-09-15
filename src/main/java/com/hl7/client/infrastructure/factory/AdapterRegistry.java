package com.hl7.client.infrastructure.factory;

import com.hl7.client.infrastructure.adapter.DeviceAdapter;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.ApplicationContext;
import org.springframework.stereotype.Component;

import javax.annotation.PostConstruct;
import java.util.*;
import java.util.concurrent.ConcurrentHashMap;

/**
 * 适配器注册表
 *
 * <p>自动发现和注册所有标记了{@link AdapterType}注解的适配器。
 * 该类在Spring容器启动时自动扫描所有实现了{@link DeviceAdapter}接口
 * 并标记了{@code @AdapterType}注解的类，将它们注册到内部注册表中。</p>
 *
 * <h3>工作原理：</h3>
 * <ol>
 *   <li>在{@code @PostConstruct}阶段扫描所有DeviceAdapter实现类</li>
 *   <li>检查类是否标记了{@code @AdapterType}注解</li>
 *   <li>根据注解中的连接类型和优先级进行注册</li>
 *   <li>按优先级对同类型的适配器进行排序</li>
 * </ol>
 *
 * <h3>使用示例：</h3>
 * <pre>{@code
 * // 获取网络适配器
 * DeviceAdapter adapter = adapterRegistry.getAdapter("NETWORK");
 *
 * // 检查是否支持某种连接类型
 * boolean supported = adapterRegistry.isSupported("SERIAL");
 *
 * // 获取所有支持的连接类型
 * Set<String> types = adapterRegistry.getSupportedConnectionTypes();
 * }</pre>
 *
 * @author HL7-Client
 * @version 1.0
 * @since 1.0
 * @see AdapterType
 * @see DeviceAdapter
 */
@Slf4j
@Component
public class AdapterRegistry {

    private final ApplicationContext applicationContext;
    private final Map<String, List<AdapterInfo>> adapterMap = new ConcurrentHashMap<>();

    @Autowired
    public AdapterRegistry(ApplicationContext applicationContext) {
        this.applicationContext = applicationContext;
    }

    /**
     * 初始化注册表，扫描并注册所有适配器
     */
    @PostConstruct
    public void initialize() {
        scanAndRegisterAdapters();
        logRegisteredAdapters();
    }

    /**
     * 扫描并注册适配器
     */
    private void scanAndRegisterAdapters() {
        Map<String, DeviceAdapter> adapters = applicationContext.getBeansOfType(DeviceAdapter.class);

        for (Map.Entry<String, DeviceAdapter> entry : adapters.entrySet()) {
            DeviceAdapter adapter = entry.getValue();
            Class<?> adapterClass = adapter.getClass();

            AdapterType adapterType = adapterClass.getAnnotation(AdapterType.class);
            if (adapterType != null) {
                registerAdapter(adapter, adapterType);
            } else {
                log.debug("适配器 {} 未标记@AdapterType注解，跳过注册", adapterClass.getSimpleName());
            }
        }
    }

    /**
     * 注册适配器
     *
     * @param adapter 适配器实例
     * @param adapterType 适配器类型注解
     */
    private void registerAdapter(DeviceAdapter adapter, AdapterType adapterType) {
        String[] connectionTypes = adapterType.value();
        int priority = adapterType.priority();
        String description = adapterType.description();

        AdapterInfo adapterInfo = new AdapterInfo(adapter, priority, description);

        for (String connectionType : connectionTypes) {
            String normalizedType = connectionType.toUpperCase();
            adapterMap.computeIfAbsent(normalizedType, k -> new ArrayList<>()).add(adapterInfo);
            log.debug("注册适配器: {} -> {} (优先级: {})", normalizedType,
                adapter.getClass().getSimpleName(), priority);
        }

        // 对每个连接类型的适配器列表按优先级排序
        for (List<AdapterInfo> adapters : adapterMap.values()) {
            adapters.sort(Comparator.comparingInt(AdapterInfo::getPriority));
        }
    }

    /**
     * 获取指定连接类型的适配器
     *
     * @param connectionType 连接类型
     * @return 适配器实例，如果没有找到返回null
     */
    public DeviceAdapter getAdapter(String connectionType) {
        String normalizedType = connectionType.toUpperCase();
        List<AdapterInfo> adapters = adapterMap.get(normalizedType);

        if (adapters == null || adapters.isEmpty()) {
            log.warn("未找到连接类型 {} 的适配器", connectionType);
            return null;
        }

        // 返回优先级最高的适配器
        AdapterInfo adapterInfo = adapters.get(0);
        log.debug("为连接类型 {} 选择适配器: {} (优先级: {})",
            connectionType, adapterInfo.getAdapter().getClass().getSimpleName(),
            adapterInfo.getPriority());

        return adapterInfo.getAdapter();
    }

    /**
     * 获取指定连接类型的所有适配器
     *
     * @param connectionType 连接类型
     * @return 适配器列表
     */
    public List<DeviceAdapter> getAllAdapters(String connectionType) {
        String normalizedType = connectionType.toUpperCase();
        List<AdapterInfo> adapters = adapterMap.get(normalizedType);

        if (adapters == null) {
            return Collections.emptyList();
        }

        return adapters.stream()
            .map(AdapterInfo::getAdapter)
            .collect(ArrayList::new, ArrayList::add, ArrayList::addAll);
    }

    /**
     * 获取所有支持的连接类型
     *
     * @return 连接类型集合
     */
    public Set<String> getSupportedConnectionTypes() {
        return new HashSet<>(adapterMap.keySet());
    }

    /**
     * 检查是否支持指定的连接类型
     *
     * @param connectionType 连接类型
     * @return 是否支持
     */
    public boolean isSupported(String connectionType) {
        return adapterMap.containsKey(connectionType.toUpperCase());
    }

    /**
     * 获取适配器信息
     *
     * @param connectionType 连接类型
     * @return 适配器信息列表
     */
    public List<AdapterInfo> getAdapterInfo(String connectionType) {
        String normalizedType = connectionType.toUpperCase();
        List<AdapterInfo> adapters = adapterMap.get(normalizedType);
        return adapters != null ? new ArrayList<>(adapters) : Collections.emptyList();
    }

    /**
     * 记录已注册的适配器
     */
    private void logRegisteredAdapters() {
        log.info("适配器注册完成，共注册 {} 种连接类型:", adapterMap.size());
        for (Map.Entry<String, List<AdapterInfo>> entry : adapterMap.entrySet()) {
            String connectionType = entry.getKey();
            List<AdapterInfo> adapters = entry.getValue();
            log.info("  {} -> {} 个适配器", connectionType, adapters.size());
            for (AdapterInfo adapterInfo : adapters) {
                log.debug("    - {} (优先级: {}, 描述: {})",
                    adapterInfo.getAdapter().getClass().getSimpleName(),
                    adapterInfo.getPriority(),
                    adapterInfo.getDescription());
            }
        }
    }

    /**
     * 适配器信息类
     */
    public static class AdapterInfo {
        private final DeviceAdapter adapter;
        private final int priority;
        private final String description;

        public AdapterInfo(DeviceAdapter adapter, int priority, String description) {
            this.adapter = adapter;
            this.priority = priority;
            this.description = description;
        }

        public DeviceAdapter getAdapter() {
            return adapter;
        }

        public int getPriority() {
            return priority;
        }

        public String getDescription() {
            return description;
        }

        @Override
        public String toString() {
            return String.format("AdapterInfo{adapter=%s, priority=%d, description='%s'}",
                adapter.getClass().getSimpleName(), priority, description);
        }
    }
}
