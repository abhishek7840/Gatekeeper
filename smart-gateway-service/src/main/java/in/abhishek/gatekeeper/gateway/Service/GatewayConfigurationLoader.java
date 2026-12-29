package in.abhishek.gatekeeper.gateway.Service;


import in.abhishek.gatekeeper.gateway.Client.ManagementApiClient;
import in.abhishek.gatekeeper.gateway.dto.responseDTO.GatewayRoute;
import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.stereotype.Component;

import java.util.List;

@Component
public class GatewayConfigurationLoader implements ApplicationRunner {

    private ManagementApiClient managementApiClient;
    private RouteRegistry routeRegistry;

    public GatewayConfigurationLoader(ManagementApiClient managementApiClient,
                                      RouteRegistry routeRegistry){
        this.managementApiClient = managementApiClient;
        this.routeRegistry = routeRegistry;
    }

    @Override
    public void run(ApplicationArguments args) throws Exception {
        refresh();
    }
    public void refresh(){
        List<GatewayRoute> routes = managementApiClient.fetchActiveRoutes();
        routeRegistry.replaceAll(routes);
    }
}
