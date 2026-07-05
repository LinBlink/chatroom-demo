package my.test.chatroombackend.websocket.principal;

import lombok.RequiredArgsConstructor;

import java.security.Principal;

/**
 * @description:
 * @author: LOCRIAN_V
 * @date: 7/4/2026 2:06 PM
 */

@RequiredArgsConstructor
public class StompPrincipal implements Principal {

    private final String name;

    @Override
    public String getName() {
        return name;
    }
}
