package io.github.festproject.domain;

import java.util.List;
import java.util.concurrent.Callable;
import java.util.concurrent.StructuredTaskScope;

import org.eclipse.microprofile.config.inject.ConfigProperty;
import org.eclipse.microprofile.rest.client.inject.RestClient;

import io.github.festproject.domain.model.WeatherStatus;
import io.github.festproject.infrastructure.remote.WeatherApiClient;
import jakarta.enterprise.context.ApplicationScoped;
import jakarta.inject.Inject;

/**
 * 天気情報を提供するサービスクラス
 */
@ApplicationScoped
public class WeatherService {

    @Inject
    @RestClient
    private WeatherApiClient weatherApiClient;

    @ConfigProperty(name = "openweathermap.api.key")
    private String apiKey;

    /**
     * 指定された都市の天気情報を取得する
     * @param cities 都市名のリスト
     * @return 各都市の天気情報のリスト
     */
    @SuppressWarnings("preview")
    public List<WeatherStatus> getWeatherStatus(List<String> cities) throws Exception {
        try (var scope = new StructuredTaskScope.ShutdownOnFailure()) {
            List<StructuredTaskScope.Subtask<WeatherStatus>> subtasks = cities.stream()
                .map(city -> scope.fork(new Callable<WeatherStatus>() {
                    @Override
                    public WeatherStatus call() throws Exception {
                        // スレッドの詳細をダンプ
                        Thread current = Thread.currentThread();
                        System.out.printf("DEBUG: City=%s, Thread=%s, isVirtual=%s%n",
                            city, current, current.isVirtual());
                        var res = weatherApiClient.getByCity(city, "metric", apiKey);
                        if (res.wind().speed() > 10.0) {
                            return new WeatherStatus.Storm(res.wind().speed(), 0.0);
                        } else {
                            return new WeatherStatus.Clear(res.main().temp());
                        }
                    }
                }))
                .toList();

            scope.join();
            scope.throwIfFailed(e -> new RuntimeException("Failed to fetch weather data", e));
            return subtasks.stream()
                .map(StructuredTaskScope.Subtask::get)
                .toList();
        }
    }
}
