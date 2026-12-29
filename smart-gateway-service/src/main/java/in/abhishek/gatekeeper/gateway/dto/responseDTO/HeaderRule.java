package in.abhishek.gatekeeper.gateway.dto.responseDTO;

import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter
@Setter
@NoArgsConstructor
public class HeaderRule {

    private Long id;
    private String direction;
    private String action;
    private String headerName;
    private String headerValue;
}