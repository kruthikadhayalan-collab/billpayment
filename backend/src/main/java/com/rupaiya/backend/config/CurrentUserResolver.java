package com.rupaiya.backend.config;

import com.rupaiya.backend.dao.SessionDao;
import org.springframework.stereotype.Component;

@Component
public class CurrentUserResolver {

    private final SessionDao sessionDao;

    public CurrentUserResolver(SessionDao sessionDao) {
        this.sessionDao = sessionDao;
    }

    /* Every protected endpoint calls this first. Throws UnauthorizedException
       (handled globally, returns 401) if the token is missing or expired -
       controllers never have to check this themselves. */
    public String resolveUserId(String authHeader) {
        if (authHeader == null || !authHeader.startsWith("Bearer ")) {
            throw new UnauthorizedException("Missing or malformed Authorization header.");
        }
        String token = authHeader.substring("Bearer ".length());
        return sessionDao.resolveUserId(token)
                .orElseThrow(() -> new UnauthorizedException("Session expired. Please log in again."));
    }
}
