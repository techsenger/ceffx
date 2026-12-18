/*
 * Copyright 2026 Pavel Castornii.
 *
 * Licensed under the BSD 3-Clause License. See LICENSE file for details.
 */

package com.techsenger.ceffx.demo;

import atlantafx.base.theme.Styles;
import com.techsenger.ceffx.core.CefApp;
import com.techsenger.ceffx.core.CefBrowserSettings;
import com.techsenger.ceffx.core.CefClient;
import com.techsenger.ceffx.core.CefSettings;
import com.techsenger.ceffx.core.browser.CefBrowser;
import com.techsenger.ceffx.core.browser.CefBrowserFactory;
import com.techsenger.ceffx.core.browser.CefFrame;
import com.techsenger.ceffx.core.callback.CefCommandLine;
import com.techsenger.ceffx.core.handler.CefAppHandlerAdapter;
import com.techsenger.ceffx.core.handler.CefCursorUtils;
import com.techsenger.ceffx.core.handler.CefDisplayHandlerAdapter;
import com.techsenger.ceffx.core.handler.CefFocusHandlerAdapter;
import com.techsenger.ceffx.core.handler.CefLifeSpanHandlerAdapter;
import com.techsenger.ceffx.core.handler.CefLoadHandlerAdapter;
import com.techsenger.ceffx.core.handler.CefPrintHandlerAdapter;
import com.techsenger.ceffx.core.misc.CefPrintSettings;
import com.techsenger.ceffx.core.network.CefRequest;
import com.techsenger.ceffx.demo.registrars.ModuleControlRegistrar;
import com.techsenger.ceffx.demo.registrars.ModuleSlotRegistrar;
import com.techsenger.ceffx.demo.slots.ShellSlots;
import com.techsenger.ceffx.demo.tab.BrowserTabParams;
import com.techsenger.ceffx.demo.tab.BrowserTabPort;
import com.techsenger.ceffx.demo.tab.BrowserTabView;
import com.techsenger.ceffx.demo.tab.BrowserTabViewModel;
import com.techsenger.ceffx.demo.tab.ChangeSource;
import com.techsenger.ceffx.natives.NativeDeployer;
import com.techsenger.ceffx.natives.NativeProps;
import com.techsenger.shellfx.base.registrar.RegistrarManager;
import com.techsenger.shellfx.core.DefaultShellContext;
import com.techsenger.shellfx.core.DefaultShellParams;
import com.techsenger.shellfx.core.DefaultShellView;
import com.techsenger.shellfx.core.DefaultShellViewModel;
import com.techsenger.shellfx.core.ShellConfig;
import com.techsenger.shellfx.core.ShellPort;
import com.techsenger.shellfx.core.ShellView;
import com.techsenger.shellfx.core.config.ConfigData;
import com.techsenger.shellfx.core.config.DefaultConfigManager;
import com.techsenger.shellfx.core.settings.ShellSettings;
import com.techsenger.shellfx.core.tab.TabContainerView;
import com.techsenger.shellfx.core.window.AbstractWindowView;
import com.techsenger.shellfx.core.window.WindowType;
import com.techsenger.shellfx.devtools.registrars.DevtoolsBundleRegistrar;
import com.techsenger.shellfx.dialogs.alert.AlertDialogButtons;
import com.techsenger.shellfx.dialogs.alert.AlertDialogParams;
import com.techsenger.shellfx.dialogs.alert.AlertDialogType;
import com.techsenger.shellfx.dialogs.alert.AlertDialogView;
import com.techsenger.shellfx.dialogs.alert.AlertDialogViewModel;
import com.techsenger.shellfx.dialogs.progress.ProgressDialogConfig;
import com.techsenger.shellfx.dialogs.progress.ProgressDialogParams;
import com.techsenger.shellfx.dialogs.progress.ProgressDialogView;
import com.techsenger.shellfx.dialogs.progress.ProgressDialogViewModel;
import com.techsenger.shellfx.dialogs.registrars.DialogsBundleRegistrar;
import com.techsenger.shellfx.icons.Fonts;
import com.techsenger.shellfx.icons.IconStylesheetFactory;
import com.techsenger.shellfx.layout.registrars.LayoutBundleRegistrar;
import com.techsenger.shellfx.layout.tabhost.TabHostParams;
import com.techsenger.shellfx.layout.tabhost.TabHostView;
import com.techsenger.shellfx.layout.tabhost.TabHostViewModel;
import com.techsenger.shellfx.material.icon.FontIconView;
import com.techsenger.shellfx.material.icon.PlainFontIcon;
import com.techsenger.shellfx.material.registrars.MaterialBundleRegistrar;
import com.techsenger.shellfx.material.style.Density;
import com.techsenger.shellfx.material.style.StyleClasses;
import com.techsenger.shellfx.material.style.Stylesheet;
import com.techsenger.shellfx.material.tabpane.SlantedTabPanePro;
import com.techsenger.shellfx.material.theme.AtlantaFxTheme;
import com.techsenger.shellfx.shared.registrars.SharedBundleRegistrar;
import com.techsenger.tabpanepro.core.TabPanePro;
import com.techsenger.tabpanepro.core.skin.TabPaneProSkin;
import com.techsenger.tabpanepro.core.skin.TabPaneProSkin.TabHeaderArea;
import java.io.IOException;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.EnumSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.concurrent.atomic.AtomicReference;
import javafx.application.Application;
import javafx.application.Platform;
import javafx.geometry.BoundingBox;
import javafx.geometry.Dimension2D;
import javafx.geometry.Insets;
import javafx.scene.control.Button;
import javafx.scene.layout.StackPane;
import javafx.scene.text.Font;
import javafx.stage.Stage;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

/**
 * Demo application.
 *
 * <p>The closing process follows these steps:
 *
 * <p><b>If there are open tabs:</b>
 * <ol>
 *     <li>A window close is triggered.</li>
 *     <li>{@code shellViewModel.getOnCloseRequest()} is invoked.</li>
 *     <li>{@code shellViewModel.closeSafely()} is called.</li>
 *     <li>All tabs are deinitialized.</li>
 *     <li>Each tab performs {@code postDeinitialize()}, which calls {@code browser.close(boolean)}.</li>
 *     <li>{@code CefLifeSpanHandler.onBeforeClose()} is invoked.</li>
 *     <li>{@code CefApp.dispose()} is invoked.</li>
 * </ol>
 *
 * <p><b>If there are no open tabs:</b>
 * <ol>
 *     <li>A window close is triggered.</li>
 *     <li>{@code shellViewModel.getOnCloseRequest()} is invoked.</li>
 *     <li>{@code shellViewModel.closeSafely()} is called.</li>
 *     <li>{@code shellViewModel.getOnClosed()} is invoked.</li>
 *     <li>{@code CefApp.dispose()} is invoked.</li>
 * </ol>
 *
 * @author Pavel Castornii
 */
public class Demo extends Application {

    private static final Logger logger = LoggerFactory.getLogger(Demo.class);

    private static final Object TAB_COMPONENT = new Object();

    private static final Map<NativeDeployer.Operation, Double> OPERATION_WEIGHTS = Map.of(
            NativeDeployer.Operation.DOWNLOAD_CEF, 0.55,
            NativeDeployer.Operation.EXTRACT_CEF, 0.40,
            NativeDeployer.Operation.EXTRACT_CEFFX, 0.05
    );

    public static void main(String[] args) throws IOException {
        Application.launch(Demo.class);
    }

    private static CefSettings createCefSettings() {
        CefSettings settings = new CefSettings();
        settings.windowless_rendering_enabled = true;
        if (NativeProps.CEF_PLATFORM.startsWith("mac")) {
            settings.multi_threaded_message_loop = false;
            settings.external_message_pump = true;
        } else {
            settings.multi_threaded_message_loop = true;
            settings.external_message_pump = false;
        }
        settings.command_line_args_disabled = false;
        return settings;
    }

    private static ShellSettings createShellSettings() {
        var settings = new DemoSettings();
        var appearance = settings.getAppearance();
        appearance.setRegularFont(Font.font("System", 14));
        appearance.setMonospaceFont(Font.font("Monospace", 14));
        appearance.setTheme(AtlantaFxTheme.CUPERTINO_DARK);
        appearance.setDensity(Density.S);
        return settings;
    }

    /**
     * Returns the {@link BrowserTabPort} associated with {@code browser}, or {@code null} if none has been
     * set yet.
     *
     * <p>CEF client handler callbacks (e.g. {@code onLoadStart}, {@code onAddressChange},
     * {@code onCursorChange}) can fire on the CEF thread as soon as the browser is created, but
     * {@code TAB_COMPONENT} is only set later, from the JavaFX Application Thread via
     * {@link Platform#runLater}, once the tab's UI view model has been constructed. This creates a window
     * where a handler may run before the property has been set. Callers must check the result for
     * {@code null} rather than assuming it is always populated by the time a handler fires.
     *
     * @param browser the browser to look up the tab port for
     * @return the associated {@link BrowserTabPort}, or {@code null} if not yet set
     */
    private static BrowserTabPort getTabPort(CefBrowser browser) {
        BrowserTabPort tabPort = (BrowserTabPort) browser.getProperties().get(TAB_COMPONENT);
        return tabPort;
    }

    private final AtomicInteger browserCount = new AtomicInteger();

    private ShellView<?> shell;

    private TabContainerView<?> workspace;

    private CefClient client;

    private volatile boolean exiting;

    @Override
    public void start(Stage stage) throws Exception {
        var shell = createShell(stage);
        createWorkspace();
        createMainMenu();
        var nativesPath = Paths.get(System.getProperty("ceffx.natives.path"));
        stage.setOnShown(e -> checkNatives(nativesPath));
        shell.setVisible(true);
    }

    private ShellPort createShell(Stage stage) {
        var settings = createShellSettings();
        var context = new DefaultShellContext(settings, new DefaultConfigManager(new ConfigData()), getHostServices());
        // the texts must be registered before any component that shows them is created
        new RegistrarManager(List.of(
                new SharedBundleRegistrar(context.getBundleRegistry()),
                new LayoutBundleRegistrar(context.getBundleRegistry()),
                new MaterialBundleRegistrar(context.getBundleRegistry()),
                new DialogsBundleRegistrar(context.getBundleRegistry()),
                new DevtoolsBundleRegistrar(context.getBundleRegistry()))).registerAll();

        // creating application stylesheets
        var defaultIconFont = Fonts.MATERIAL_DESIGN_ICONS;
        FontIconView.setDefaultIconFamily(defaultIconFont.getFamily());
        var stylesheetRegistry = context.getStylesheetRegistry();
        stylesheetRegistry.register(AbstractWindowView.createDefaultStylesheets());
        stylesheetRegistry.register(IconStylesheetFactory.forDefaultFont(defaultIconFont));
        stylesheetRegistry.register(IconStylesheetFactory.forAllModules());
        stylesheetRegistry.register(new Stylesheet(Demo.class.getResource("demo.css").toExternalForm()));

        var shellParams = new DefaultShellParams(new ShellConfig(), context);
        var shellViewModel = new DefaultShellViewModel<>(shellParams);
        var shellView = new DefaultShellView<>(shellViewModel, context, stage, ShellSlots.MAIN_MENU);
        this.shell = shellView;
        shellView.initialize();
        shellView.getWindow().getScene().getRoot().getStyleClass().add(StyleClasses.DENSITY_S);
        shellViewModel.setTitle("CEFFX Demo");
        shellViewModel.setOnCloseRequest(() -> {
            if (workspace.getComposer().getTabs().isEmpty()) {
                shellViewModel.setOnClosed(() -> {
                    CefApp.runLater(() -> CefApp.getInstance().dispose());
                });
            } else {
                exiting = true;
            }
            shellViewModel.closeSafely();
        });
        return shellViewModel;
    }

    private void createWorkspace() {
        var context = shell.getContext();
        var params = new TabHostParams(null, context.getBundleRegistry());
        var viewModel = new TabHostViewModel<>(params);
        var workspaceView = new TabHostView<>(viewModel, SlantedTabPanePro::new);
        workspaceView.initialize();
        workspaceView.getNode().getStyleClass().add(StyleClasses.SIZE_L);
        workspaceView.getNode().getStyleClass().add("workspace");
        this.workspace = workspaceView;
        TabPanePro tabPane = workspaceView.getNode();
        tabPane.setTabMaxWidth(220);
        TabPaneProSkin skin = (TabPaneProSkin) tabPane.getSkin();
        TabHeaderArea tabHeaderArea = skin.getTabHeaderArea();
        StackPane stickyArea = tabHeaderArea.getStickyArea();
        stickyArea.setPadding(new Insets(2, 0, 0, 0));
        var newTabButton = new Button(null, new FontIconView(new PlainFontIcon(0xF0415)));
        newTabButton.getStyleClass().addAll(Styles.FLAT, StyleClasses.SQUARE);
        newTabButton.setOnAction((e) -> onNewTab(null));
        stickyArea.getChildren().add(newTabButton);
        shell.getComposer().addWorkspace(workspaceView);
    }

    private void createMainMenu() {
        new ModuleSlotRegistrar(shell).register();
        new ModuleControlRegistrar(shell, this::onNewTab).register();
        shell.upgradeMenuBar();
    }

    private void checkNatives(Path nativesPath) {
        try {
            var completedOperations = NativeDeployer.getStatus(nativesPath);
            if (completedOperations.size() < NativeDeployer.Operation.values().length) {
                var pendingOperations = EnumSet.allOf(NativeDeployer.Operation.class);
                pendingOperations.removeAll(completedOperations);
                var dialogParams = new AlertDialogParams(shell.getContext(), WindowType.TOP_LEVEL,
                        AlertDialogType.CONFIRMATION);
                var dialogViewModel = new AlertDialogViewModel<>(dialogParams);
                var dialogView = new AlertDialogView<>(dialogViewModel, shell.getContext().getStylesheetRegistry());
                dialogView.initialize();
                dialogViewModel.setMessage("Natives are not ready. Would you like to deploy them now?");
                dialogViewModel.setOnResult((button) -> {
                    dialogViewModel.closeSafely();
                    if (button == AlertDialogButtons.YES) {
                        deployNatives(nativesPath, pendingOperations);
                    }
                });
                dialogView.getWindow().initOwner(shell.getWindow());
                dialogViewModel.setVisible(true);
            } else {
                initCef(nativesPath);
            }
        } catch (Throwable t) {
            logger.error("Error checking natives", t);
        }
    }

    private void deployNatives(Path nativesPath, Set<NativeDeployer.Operation> pendingOperations) {
        try {
            var dialogParams = new ProgressDialogParams(new ProgressDialogConfig(), shell.getContext(),
                    WindowType.TOP_LEVEL);
            var dialogViewModel = new ProgressDialogViewModel<>(dialogParams);
            var dialogView = new ProgressDialogView<>(dialogViewModel, shell.getContext().getStylesheetRegistry());
            dialogView.initialize();
            dialogViewModel.setTitle("Deploying Natives");
            dialogViewModel.setProgress(0);
            dialogView.getWindow().initOwner(shell.getWindow());
            dialogViewModel.setVisible(true);
            Thread.startVirtualThread(() -> {
                var lastOp = new AtomicReference<NativeDeployer.Operation>();
                var completedOps = EnumSet.noneOf(NativeDeployer.Operation.class);
                try {
                    NativeDeployer.deploy(nativesPath, (op, progress) -> {
                        Platform.runLater(() -> {
                            dialogViewModel.setMessage("Operation: " + op);
                            var previousOp = lastOp.getAndSet(op);
                            if (previousOp != op) {
                                if (previousOp != null) {
                                    completedOps.add(previousOp);
                                }
                            }
                            var totProgress = computeOverallProgress(pendingOperations, completedOps, op, progress);
                            dialogViewModel.setProgress(totProgress);
                        });
                    });
                    Thread.sleep(700);
                    Platform.runLater(() -> {
                        dialogViewModel.closeSafely();
                        initCef(nativesPath);
                    });
                } catch (Exception ex) {
                    logger.error("Error deploying natives", ex);
                    Platform.runLater(() -> dialogViewModel.closeSafely());
                }
            });
        } catch (Throwable t) {
            logger.error("Error deploying natives", t);
        }
    }

    private double computeOverallProgress(Set<NativeDeployer.Operation> pendingOperations,
            Set<NativeDeployer.Operation> completedOps, NativeDeployer.Operation currentOp, double currentOpProgress) {
        double completedWeight = 0;
        double totalWeight = 0;
        for (var op : pendingOperations) {
            var weight = OPERATION_WEIGHTS.get(op);
            totalWeight += weight;
            if (op == currentOp) {
                completedWeight += weight * currentOpProgress;
            } else if (completedOps.contains(op)) {
                completedWeight += weight;
            }
        }
        return totalWeight > 0 ? completedWeight / totalWeight : 1.0;
    }

    private void initCef(Path path) {
        try {
            var macFrameworkDir = path.resolve("Frameworks").resolve("Chromium Embedded Framework.framework");
            CefApp.startup(new String[]{ "--framework-dir-path=" + macFrameworkDir.toAbsolutePath()});
            CefApp.addAppHandler(new CefAppHandlerAdapter(null) {
                @Override
                public void onBeforeCommandLineProcessing(String processType, CefCommandLine commandLine) {
                    // commandLine.appendSwitchWithValue("force-dark-mode", "1");
                    commandLine.appendSwitchWithValue("enable-features", "WebUIDarkMode,ForceDarkMode");
                    if (NativeProps.CEF_PLATFORM.startsWith("mac")) {
                        commandLine.appendSwitchWithValue("framework-dir-path",
                                macFrameworkDir.toAbsolutePath().toString());
                        var mainBundlePath = path.resolve("Frameworks").resolve("ceffx Helper.app");
                        commandLine.appendSwitchWithValue("main-bundle-path",
                                mainBundlePath.toAbsolutePath().toString());
                    }
                }
            });

            var cefApp = CefApp.getInstance(createCefSettings());

            CefApp.runLater(() -> {
                // one client for all tabs
                client = CefApp.getInstance().createClient();

                client.addLifeSpanHandler(new CefLifeSpanHandlerAdapter() {
                    @Override
                    public void onBeforeClose(CefBrowser browser) {
                        if (browserCount.decrementAndGet() == 0 && exiting) {
                            CefApp.runLater(() -> CefApp.getInstance().dispose());
                        }
                    }
                });
                client.addDisplayHandler(new CefDisplayHandlerAdapter() {
                    @Override
                    public void onTitleChange(CefBrowser browser, String title) {
                        super.onTitleChange(browser, title);
                        var tabPort = getTabPort(browser);
                        if (tabPort != null) {
                            Platform.runLater(() -> tabPort.onTitleChanged(title));
                        }
                    }

                    @Override
                    public void onFaviconURLChange(CefBrowser browser, String[] iconUrls) {
                        super.onFaviconURLChange(browser, iconUrls);
                        var tabPort = getTabPort(browser);
                        if (tabPort != null) {
                            Platform.runLater(() -> tabPort.onFaviconUrlChanged(iconUrls));
                        }
                    }

                    @Override
                    public void onAddressChange(CefBrowser browser, CefFrame frame, String url) {
                        var tabPort = getTabPort(browser);
                        if (tabPort != null) {
                            Platform.runLater(() -> tabPort.onAddressChanged(url, ChangeSource.BROWSER));
                        }
                    }

                    @Override
                    public boolean onCursorChange(CefBrowser browser, int cursorType) {
                        var tabPort = getTabPort(browser);
                        if (tabPort != null) {
                            Platform.runLater(() -> tabPort.onCursorChanged(CefCursorUtils.getCursor(cursorType)));
                        }
                        return true;
                    }
                });
                client.addLoadHandler(new CefLoadHandlerAdapter() {
                    @Override
                    public void onLoadStart(CefBrowser browser, CefFrame frame,
                                            CefRequest.TransitionType transitionType) {
                        if (frame.isMain()) {
                            CefApp.runLater(() -> {
                                var devToolsClient = browser.getDevToolsClient();
                                if (devToolsClient != null) {
                                    devToolsClient.executeDevToolsMethod("Emulation.setAutoDarkModeOverride",
                                        "{ \"enabled\": true }"
                                    );
                                }
                            });
                        }
                    }
                });
                client.addFocusHandler(new CefFocusHandlerAdapter() {
                    @Override
                    public void onTakeFocus(CefBrowser browser, boolean next) {
                        super.onTakeFocus(browser, next);
                        var tabPort = getTabPort(browser);
                        if (tabPort != null) {
                            Platform.runLater(() -> tabPort.onTakeFocusFromBrowser());
                        }
                    }
                });
                client.addPrintHandler(new CefPrintHandlerAdapter() {
                    @Override
                    public void onPrintSettings(CefBrowser browser, CefPrintSettings settings, boolean getDefaults) {
                        // settings.setDeviceName(...);
                        settings.setPrinterPrintableArea(
                            new Dimension2D(300, 300),
                            new BoundingBox(0, 0, 300, 300),
                            false
                        );
                    }
                });
            });
        } catch (Throwable t) {
            logger.error("Error initializing CEF", t);
        }
    }

    private void onNewTab(String url) {
        CefApp.runLater(()-> {
            try {
                var browserSettings = new CefBrowserSettings();
                var browser = CefBrowserFactory.create(client, url, true, false, null, browserSettings);
                browser.setWindowlessFrameRate(60);
                browserCount.incrementAndGet();
                Platform.runLater(() -> {
                    var tabParams = new BrowserTabParams(browser);
                    var tabViewModel = new BrowserTabViewModel<>(tabParams);
                    var tabView = new BrowserTabView<>(tabViewModel, shell, browser.getPane());
                    tabView.initialize();
                    browser.getProperties().put(TAB_COMPONENT, tabViewModel);
                    workspace.getComposer().addTab(tabView);
                });
            } catch (Throwable ex) {
                logger.error("Error creating browser", ex);
            }
        });
    }
}
