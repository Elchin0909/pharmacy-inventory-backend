package com.example.pharmacyinventory.config;

import java.io.IOException;

import org.hibernate.SessionFactory;
import org.hibernate.stat.Statistics;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;

import com.example.pharmacyinventory.security.CurrentUser;

import jakarta.persistence.EntityManagerFactory;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

@Component
public class RequestLoggingFilter extends OncePerRequestFilter {
    private static final Logger logger = LoggerFactory.getLogger(RequestLoggingFilter.class);
    private final EntityManagerFactory entityManagerFactory;

    public RequestLoggingFilter(EntityManagerFactory entityManagerFactory) {
        this.entityManagerFactory = entityManagerFactory;
    }

    @Override
    protected void doFilterInternal(
            HttpServletRequest request,
            HttpServletResponse response,
            FilterChain filterChain
    ) throws ServletException, IOException {
        long start = System.currentTimeMillis();
        Statistics stats = getStatistics();
        long beforeQueries = stats != null ? stats.getQueryExecutionCount() : 0L;

        filterChain.doFilter(request, response);

        long duration = System.currentTimeMillis() - start;
        String user = "anonymous";
        try {
            user = String.valueOf(CurrentUser.userId());
        } catch (Exception ignored) {
        }

        if (stats != null) {
            long afterQueries = stats.getQueryExecutionCount();
            long queryCount = afterQueries - beforeQueries;
            logger.info("[REQ] {} {} user={} status={} durationMs={} queries={}",
                    request.getMethod(),
                    request.getRequestURI(),
                    user,
                    response.getStatus(),
                    duration,
                    queryCount);
        } else {
            logger.info("[REQ] {} {} user={} status={} durationMs={}",
                    request.getMethod(),
                    request.getRequestURI(),
                    user,
                    response.getStatus(),
                    duration);
        }
    }

    private Statistics getStatistics() {
        try {
            SessionFactory sessionFactory = entityManagerFactory.unwrap(SessionFactory.class);
            Statistics statistics = sessionFactory.getStatistics();
            return statistics.isStatisticsEnabled() ? statistics : null;
        } catch (Exception ignored) {
            return null;
        }
    }
}
