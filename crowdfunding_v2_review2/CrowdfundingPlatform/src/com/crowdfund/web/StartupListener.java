package com.crowdfund.web;

import com.crowdfund.db.DatabaseInitializer;
import com.crowdfund.exception.DataAccessException;
import com.crowdfund.service.ActivityLogger;

import jakarta.servlet.ServletContextEvent;
import jakarta.servlet.ServletContextListener;

/**
 * Runs once when the web application starts and once when it stops.
 *
 * <p>On start it prepares the database and starts the background activity-log
 * thread; on stop it shuts the logger down cleanly. Using a
 * {@link ServletContextListener} keeps this start-up logic out of the servlets
 * themselves - another code-quality improvement.</p>
 */
public class StartupListener implements ServletContextListener {

    @Override
    public void contextInitialized(ServletContextEvent event) {
        try {
            DatabaseInitializer.ensureSchema();
            event.getServletContext().log("CrowdFund: database is ready.");
        } catch (DataAccessException e) {
            event.getServletContext().log("CrowdFund: database NOT ready - " + e.getMessage());
        }
        ActivityLogger.getInstance().start();
    }

    @Override
    public void contextDestroyed(ServletContextEvent event) {
        ActivityLogger.getInstance().stop();
    }
}
