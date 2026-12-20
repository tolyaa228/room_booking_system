package org.acme.booking.discovery;

import io.quarkus.runtime.ShutdownEvent;
import io.quarkus.runtime.StartupEvent;
import io.vertx.core.Vertx;
import io.vertx.ext.consul.CheckOptions;
import io.vertx.ext.consul.ConsulClient;
import io.vertx.ext.consul.ConsulClientOptions;
import io.vertx.ext.consul.ServiceOptions;
import jakarta.enterprise.context.ApplicationScoped;
import jakarta.enterprise.event.Observes;
import org.eclipse.microprofile.config.inject.ConfigProperty;

import java.net.Inet4Address;
import java.net.InetAddress;
import java.net.NetworkInterface;
import java.util.Enumeration;
import java.util.concurrent.TimeUnit;

@ApplicationScoped
public class ConsulRegistration {

    @ConfigProperty(name = "consul.host", defaultValue = "consul")
    String consulHost;

    @ConfigProperty(name = "consul.port", defaultValue = "8500")
    int consulPort;

    @ConfigProperty(name = "consul.service.name", defaultValue = "booking-service")
    String serviceName;

    @ConfigProperty(name = "quarkus.http.port", defaultValue = "8080")
    int httpPort;

    private ConsulClient consulClient;
    private String serviceId;

    void onStart(@Observes StartupEvent event, Vertx vertx) {
        consulClient = ConsulClient.create(vertx, new ConsulClientOptions()
                .setHost(consulHost)
                .setPort(consulPort));

        String resolvedAddress = resolveContainerAddress();
        serviceId = serviceName + "-" + resolvedAddress + "-" + httpPort;
        String healthCheckUrl = "http://" + resolvedAddress + ":" + httpPort + "/q/health/live";

        ServiceOptions options = new ServiceOptions()
                .setId(serviceId)
                .setName(serviceName)
                .setAddress(resolvedAddress)
                .setPort(httpPort)
                .setCheckOptions(new CheckOptions()
                        .setHttp(healthCheckUrl)
                        .setInterval("10s")
                        .setDeregisterAfter("1m"));

        try {
            consulClient.registerService(options)
                    .toCompletionStage()
                    .toCompletableFuture()
                    .get(5, TimeUnit.SECONDS);
            System.out.println("Registered service in Consul: " + serviceId + " (" + healthCheckUrl + ")");
        } catch (Exception e) {
            System.err.println("Failed to register service in Consul (" + consulHost + ":" + consulPort + "): " + e.getMessage());
        }
    }

    void onStop(@Observes ShutdownEvent event) {
        if (consulClient == null) {
            return;
        }
        try {
            if (serviceId != null) {
                consulClient.deregisterService(serviceId)
                        .toCompletionStage()
                        .toCompletableFuture()
                        .get(5, TimeUnit.SECONDS);
                System.out.println("Deregistered service from Consul: " + serviceId);
            }
        } catch (Exception e) {
            System.err.println("Failed to deregister service from Consul: " + e.getMessage());
        } finally {
            consulClient.close();
        }
    }

    private static String resolveContainerAddress() {
        try {
            Enumeration<NetworkInterface> interfaces = NetworkInterface.getNetworkInterfaces();
            while (interfaces != null && interfaces.hasMoreElements()) {
                NetworkInterface nif = interfaces.nextElement();
                if (!nif.isUp() || nif.isLoopback()) {
                    continue;
                }
                Enumeration<InetAddress> addresses = nif.getInetAddresses();
                while (addresses.hasMoreElements()) {
                    InetAddress addr = addresses.nextElement();
                    if (!addr.isLoopbackAddress() && addr instanceof Inet4Address) {
                        return addr.getHostAddress();
                    }
                }
            }
            return InetAddress.getLocalHost().getHostAddress();
        } catch (Exception e) {
            return "127.0.0.1";
        }
    }
}
