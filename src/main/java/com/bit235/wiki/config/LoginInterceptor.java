package com.bit235.wiki.config;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;
import org.springframework.stereotype.Component;
import org.springframework.web.servlet.HandlerInterceptor;

/**
 * Blocks every /admin/** URL until somebody is logged in.
 *
 * <p>How it works: Spring MVC runs this interceptor BEFORE the controller
 * method. If the session has no {@code loggedInAdmin} attribute we redirect to
 * /login and return false, so the controller never executes. That is why a
 * visitor cannot reach the admin console by typing the URL directly.</p>
 */
@Component
public class LoginInterceptor implements HandlerInterceptor {

    @Override
    public boolean preHandle(HttpServletRequest request,
                             HttpServletResponse response,
                             Object handler) throws Exception {
        // getSession(false) => do not create a new session just to check it.
        HttpSession session = request.getSession(false);
        boolean loggedIn = session != null && session.getAttribute("loggedInAdmin") != null;
        if (!loggedIn) {
            response.sendRedirect(request.getContextPath() + "/login?required");
            return false;
        }
        return true;
    }
}