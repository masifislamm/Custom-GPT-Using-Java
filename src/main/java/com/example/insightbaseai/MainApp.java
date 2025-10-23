package com.example.insightbaseai;

import javafx.application.Application;
import javafx.fxml.FXMLLoader;
import javafx.scene.Scene;
import javafx.stage.Stage;
import com.example.insightbaseai.util.LoggerUtil;
import com.example.insightbaseai.util.ErrorHandler;
import com.example.insightbaseai.util.ConfigurationManager;

public class MainApp extends Application {

    @Override
    public void start(Stage primaryStage) throws Exception {
        // Initialize logging
        LoggerUtil.getInstance().logStartup();
        
        // Initialize error handler with primary stage
        ErrorHandler.getInstance().setPrimaryStage(primaryStage);
        
        // Initialize configuration manager
        try {
            ConfigurationManager.getInstance();
            LoggerUtil.getInstance().info("Configuration manager initialized");
        } catch (Exception e) {
            ErrorHandler.getInstance().handleException("Configuration Initialization", e);
        }
        
        try {
            // Load the main application window
            FXMLLoader loader = new FXMLLoader(getClass().getResource("/fxml/main_view.fxml"));
            
            // Load configuration for window size
            ConfigurationManager config = ConfigurationManager.getInstance();
            int width = config.getWindowWidth();
            int height = config.getWindowHeight();
            
            Scene scene = new Scene(loader.load(), width, height);
            
            // Apply CSS stylesheet
            String cssPath = getClass().getResource("/styles/simple.css").toExternalForm();
            scene.getStylesheets().add(cssPath);
            
            // Configure the primary stage
            primaryStage.setTitle("InsightBase AI - Intelligent Knowledge Management System");
            primaryStage.setScene(scene);
            primaryStage.setMinWidth(800);
            primaryStage.setMinHeight(600);
            
            // Restore maximized state
            if (config.isWindowMaximized()) {
                primaryStage.setMaximized(true);
            }
            
            // Handle window state changes
            primaryStage.widthProperty().addListener((obs, oldVal, newVal) -> {
                if (!primaryStage.isMaximized()) {
                    config.setWindowWidth(newVal.intValue());
                }
            });
            
            primaryStage.heightProperty().addListener((obs, oldVal, newVal) -> {
                if (!primaryStage.isMaximized()) {
                    config.setWindowHeight(newVal.intValue());
                }
            });
            
            primaryStage.maximizedProperty().addListener((obs, oldVal, newVal) -> {
                config.setWindowMaximized(newVal);
            });
            
            // Handle application close
            primaryStage.setOnCloseRequest(e -> {
                try {
                    // Save configuration on close
                    config.saveConfiguration();
                    LoggerUtil.getInstance().logShutdown();
                } catch (Exception ex) {
                    LoggerUtil.getInstance().error("Error during application shutdown", ex);
                }
            });
            
            // Show the window
            primaryStage.show();
            
            LoggerUtil.getInstance().info("Application started successfully");
            
            // Validate configuration after startup
            if (!config.validateConfiguration()) {
                ErrorHandler.getInstance().showWarningDialog("Configuration Warning", 
                    "Some configuration settings may need attention.", 
                    "Please check the Settings tab to ensure all values are correct.");
            }
            
        } catch (Exception e) {
            LoggerUtil.getInstance().error("Failed to start application", e);
            ErrorHandler.getInstance().handleException("Application Startup", e);
            throw e;
        }
    }

    public static void main(String[] args) {
        launch(args);
    }
}
