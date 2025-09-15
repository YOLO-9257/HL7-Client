package com.hl7.client.infrastructure.factory;

import com.hl7.client.domain.model.Device;
import com.hl7.client.infrastructure.adapter.DeviceAdapter;
import com.hl7.client.infrastructure.adapter.network.NetworkMode;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

/**
 * 设备适配器工厂
 * 根据设备类型创建对应的适配器
 * 使用注册表模式支持动态适配器发现
 */
@Slf4j
@Component
@RequiredArgsConstructor
public class DeviceAdapterFactory {

    private final AdapterRegistry adapterRegistry;

    /**
     * 创建设备适配器
     *
     * @param device 设备信息
     * @return 适配器实例
     */
    public DeviceAdapter createAdapter(Device device) {
        String connectionType = device.getConnectionType();

        // 首先尝试精确匹配
        DeviceAdapter adapter = findExactAdapter(device, connectionType);

        // 如果没有找到精确匹配，尝试通用匹配
        if (adapter == null) {
            adapter = findGenericAdapter(connectionType);
        }

        // 如果仍然没有找到，抛出异常
        if (adapter == null) {
            log.error("不支持的连接类型: {}，支持的类型: {}",
                connectionType, adapterRegistry.getSupportedConnectionTypes());
            throw new IllegalArgumentException("不支持的连接类型: " + connectionType);
        }

        // 初始化适配器
        adapter.initialize(device);
        log.info("为设备 {} 创建了 {} 类型的适配器: {}",
            device.getName(), connectionType, adapter.getClass().getSimpleName());

        return adapter;
    }

    /**
     * 查找精确匹配的适配器
     *
     * @param device 设备信息
     * @param connectionType 连接类型
     * @return 适配器实例，如果没有找到返回null
     */
    private DeviceAdapter findExactAdapter(Device device, String connectionType) {
        if ("NETWORK".equalsIgnoreCase(connectionType)) {
            return determineNetworkAdapter(device);
        }

        return adapterRegistry.getAdapter(connectionType);
    }

    /**
     * 查找通用适配器
     *
     * @param connectionType 连接类型
     * @return 适配器实例，如果没有找到返回null
     */
    private DeviceAdapter findGenericAdapter(String connectionType) {
        return adapterRegistry.getAdapter(connectionType);
    }

    /**
     * 根据连接参数确定网络适配器类型
     *
     * @param device 设备信息
     * @return 网络适配器
     */
    private DeviceAdapter determineNetworkAdapter(Device device) {
        String params = device.getConnectionParams();
        NetworkMode mode = NetworkMode.CLIENT; // 默认为客户端模式

        // 解析模式
        String[] parts = params.split(":");
        if (parts.length >= 4) {
            // 可能的格式：host:port:protocol:mode
            try {
                mode = NetworkMode.fromString(parts[3]);
            } catch (Exception e) {
                log.warn("无法解析网络模式，使用默认客户端模式: {}", e.getMessage());
            }
        } else if (parts.length == 3) {
            // 可能的格式：port:protocol:mode
            try {
                mode = NetworkMode.fromString(parts[2]);
            } catch (Exception e) {
                log.warn("无法解析网络模式，使用默认客户端模式: {}", e.getMessage());
            }
        }

        log.info("设备 {} 使用网络模式: {}", device.getName(), mode);

        // 根据模式从注册表获取适配器
        String adapterType = mode == NetworkMode.SERVER ? "NETWORK_SERVER" : "NETWORK_CLIENT";
        DeviceAdapter adapter = adapterRegistry.getAdapter(adapterType);

        if (adapter == null) {
            log.warn("未找到网络模式 {} 的适配器，尝试使用通用网络适配器", mode);
            adapter = adapterRegistry.getAdapter("NETWORK");
        }

        return adapter;
    }

    /**
     * 获取所有支持的连接类型
     *
     * @return 支持的连接类型集合
     */
    public java.util.Set<String> getSupportedConnectionTypes() {
        return adapterRegistry.getSupportedConnectionTypes();
    }

    /**
     * 检查是否支持指定的连接类型
     *
     * @param connectionType 连接类型
     * @return 是否支持
     */
    public boolean isSupported(String connectionType) {
        return adapterRegistry.isSupported(connectionType);
    }

    /**
     * 获取适配器信息
     *
     * @param connectionType 连接类型
     * @return 适配器信息列表
     */
    public java.util.List<AdapterRegistry.AdapterInfo> getAdapterInfo(String connectionType) {
        return adapterRegistry.getAdapterInfo(connectionType);
    }
}
