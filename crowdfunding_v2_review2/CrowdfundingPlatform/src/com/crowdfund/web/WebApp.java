package com.crowdfund.web;

import org.apache.catalina.Context;
import org.apache.catalina.startup.Tomcat;
import org.apache.tomcat.util.descriptor.web.FilterDef;
import org.apache.tomcat.util.descriptor.web.FilterMap;
import org.apache.tomcat.util.scan.StandardJarScanner;

import java.io.File;
import java.net.URI;

/**
 * Starts the servlet layer on an EMBEDDED Tomcat server.
 *
 * <p>In this project the web server runs alongside the Swing desktop app (see
 * {@code com.crowdfund.Main}), but it can also be started on its own by
 * running this class directly.</p>
 */
public class WebApp {

    /** Start the server and return without blocking. */
    public static Tomcat start(int port) throws Exception {
        File webappDir = findWebappDir();

        Tomcat tomcat = new Tomcat();
        tomcat.setPort(port);
        tomcat.getConnector(); // create the default HTTP connector

        Context context = tomcat.addWebapp("", webappDir.getAbsolutePath());

        // Skip scanning every jar, which speeds up start-up.
        ((StandardJarScanner) context.getJarScanner()).setScanManifest(false);

        // Start-up work (prepare the database, start the logger thread) happens
        // in the listener, not here.
        ((org.apache.catalina.core.StandardContext) context)
                .addApplicationLifecycleListener(new StartupListener());

        // ---- register the servlets ----
        addServlet(context, "login", new LoginServlet(), "/login");
        addServlet(context, "register", new RegisterServlet(), "/register");
        addServlet(context, "logout", new LogoutServlet(), "/logout");
        addServlet(context, "admin", new AdminServlet(), "/admin");
        addServlet(context, "creator", new CreatorServlet(), "/creator");
        addServlet(context, "contributor", new ContributorServlet(), "/contributor");
        addServlet(context, "campaignApi", new CampaignApiServlet(), "/api/campaigns");

        // ---- register the login/role filter ----
        FilterDef filterDef = new FilterDef();
        filterDef.setFilterName("authFilter");
        filterDef.setFilter(new AuthFilter());
        context.addFilterDef(filterDef);

        FilterMap filterMap = new FilterMap();
        filterMap.setFilterName("authFilter");
        filterMap.addURLPattern("/admin");
        filterMap.addURLPattern("/creator");
        filterMap.addURLPattern("/contributor");
        context.addFilterMap(filterMap);

        tomcat.start();
        return tomcat;
    }

    /** Run the web server on its own (web-only mode). */
    public static void main(String[] args) throws Exception {
        int port = Integer.parseInt(System.getProperty("port", "8080"));
        Tomcat tomcat = start(port);

        System.out.println();
        System.out.println("=================================================");
        System.out.println("  CrowdFund web portal is running");
        System.out.println("  Open your browser at:  http://localhost:" + port + "/");
        System.out.println("  Login with:  admin@crowd.com / admin123");
        System.out.println("  Press Ctrl+C to stop.");
        System.out.println("=================================================");

        tomcat.getServer().await();
    }

    private static void addServlet(Context context, String name,
                                   jakarta.servlet.http.HttpServlet servlet, String path) {
        Tomcat.addServlet(context, name, servlet);
        context.addServletMappingDecoded(path, name);
    }

    /** Find the 'webapp' folder that holds the JSP pages. */
    private static File findWebappDir() {
        File dir = new File("webapp");
        if (dir.isDirectory()) {
            return dir;
        }
        File base = findClassesDir();
        for (int i = 0; i < 6 && base != null; i++) {
            File candidate = new File(base, "webapp");
            if (candidate.isDirectory()) {
                return candidate;
            }
            base = base.getParentFile();
        }
        return dir;
    }

    /** Find the folder that holds the compiled .class files. */
    private static File findClassesDir() {
        try {
            URI uri = WebApp.class.getProtectionDomain().getCodeSource().getLocation().toURI();
            return new File(uri);
        } catch (Exception e) {
            return new File("out");
        }
    }
}
