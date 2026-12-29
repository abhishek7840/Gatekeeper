package in.abhishek.gatekeeper.gateway.Controller;

import in.abhishek.gatekeeper.gateway.Service.GatewayService;
import in.abhishek.gatekeeper.gateway.SmartGatewayServiceApplication;
import jakarta.servlet.http.HttpServletRequest;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.io.IOException;

@RestController
public class GatewayController {

    private final GatewayService gatewayService;

    public GatewayController(GatewayService gatewayService){
        this.gatewayService = gatewayService;
    }

    @RequestMapping("/**")
    public ResponseEntity<byte[]> proxy(HttpServletRequest request) throws IOException {
        return gatewayService.handle(request);
    }

}
