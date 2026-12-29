package in.abhishek.gatekeeper.gateway.Service;

import in.abhishek.gatekeeper.gateway.dto.responseDTO.GatewayRoute;
import in.abhishek.gatekeeper.gateway.model.CompiledRoute;
import org.springframework.data.redis.core.index.RedisIndexDefinition;
import org.springframework.http.server.PathContainer;
import org.springframework.stereotype.Service;
import org.springframework.web.util.pattern.PathPattern;
import org.springframework.web.util.pattern.PathPatternParser;
import org.springframework.web.util.pattern.PathPatternParser;

import java.util.*;
import java.util.concurrent.atomic.AtomicReference;

@Service
public class RouteRegistry {

   private final AtomicReference<List<CompiledRoute>> routes =
           new AtomicReference<>(Collections.emptyList());

   private final PathPatternParser parser =
            new PathPatternParser();


   public void replaceAll(List<GatewayRoute> gatewayRoutes){
       List<CompiledRoute> compiledRoutes = new ArrayList<>();

       if (gatewayRoutes != null){
           for(GatewayRoute route : gatewayRoutes){
               PathPattern pattern = parser.parse(route.getPathPattern());

               compiledRoutes.add(new CompiledRoute(route,pattern, sourcePrefix(route.getPathPattern())));
           }
       }

       Collections.sort(compiledRoutes, new Comparator<CompiledRoute>() {
           @Override
           public int compare(CompiledRoute o1, CompiledRoute o2) {
               return PathPattern.SPECIFICITY_COMPARATOR.compare(o1.getPathPattern(), o2.getPathPattern());
           }
       });
       routes.set(Collections.unmodifiableList(compiledRoutes));
       for (CompiledRoute route : routes.get()) {
           System.out.println("Loaded Route: "
                   + route.getGatewayRoute().getRouteId()
                   + " -> "
                   + route.getGatewayRoute().getPathPattern());
       }
       for (CompiledRoute route : compiledRoutes) {
           System.out.println("Route: " + route.getGatewayRoute().getRouteId()
                   + " | Source Prefix: " + route.getSourcePathPrefix());
       }
   }

   public Optional<CompiledRoute> find(String requestPath){
       PathContainer pathContainer = PathContainer.parsePath(requestPath);

       for(CompiledRoute route : routes.get()){
           if(route.getPathPattern().matches(pathContainer)){
               return Optional.of(route);
           }
       }
       return Optional.empty();
   }

    private String sourcePrefix(String pathPattern) {
        int secondSlash = pathPattern.indexOf('/', 1);

        if (secondSlash == -1) {
            return pathPattern;
        }

        return pathPattern.substring(0, secondSlash);
    }
}
