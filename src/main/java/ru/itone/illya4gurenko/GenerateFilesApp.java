package ru.itone.illya4gurenko;


import com.sun.net.httpserver.HttpServer;
import ru.itone.illya4gurenko.config.Base;
import ru.itone.illya4gurenko.handler.DbPopulateHandler;
import ru.itone.illya4gurenko.handler.ParametersHandler;
import ru.itone.illya4gurenko.service.db.PostgresDataSourceManager;
import ru.itone.illya4gurenko.service.dispatcher.DispatcherSyncWorker;

import java.net.InetSocketAddress;

/**
 * Главная точка входа в приложение.
 * <p>
 * Считывает конфигурацию, поднимает встроенный
 * HTTP-сервер {@link HttpServer}, регистрирует обработчик маршрутов {@link ParametersHandler}
 * и начинает прослушивание входящих подключений.
 * </p>
 */
public class GenerateFilesApp extends Base {

    public static void main(String[] args) {
        new GenerateFilesApp().startServer();
    }

    public void startServer() {
        try {
            int port = config.getServerPort();
            String endpoint = config.getServerEndpointPost();
            String dbEndpoint = config.getDbEndpointPost();

            HttpServer server = HttpServer.create(new InetSocketAddress(port), 0);
            server.createContext(endpoint, new ParametersHandler());
            server.createContext(dbEndpoint, new DbPopulateHandler());
            server.setExecutor(null);

            PostgresDataSourceManager.getInstance().init();
            DispatcherSyncWorker.getInstance().start();
            Runtime.getRuntime().addShutdownHook(new Thread(() -> {
                DispatcherSyncWorker.getInstance().stop();
                PostgresDataSourceManager.getInstance().close();
            }));

            server.start();

            info("server started on port {} with endpoint: {}", port, endpoint);
        } catch (Throwable e) {
            error("failed to start application", e);
            System.exit(1);
        }
    }
}