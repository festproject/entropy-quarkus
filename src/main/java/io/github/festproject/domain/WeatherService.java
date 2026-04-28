package io.github.festproject.domain;

import java.util.List;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.Executors;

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
    public List<WeatherStatus> getWeatherStatus(List<String> cities) throws Exception {
        try (var executor = Executors.newVirtualThreadPerTaskExecutor()) {
            List<CompletableFuture<WeatherApiClient.WeatherResponse>> futures = cities.stream()
                .map(city -> CompletableFuture.supplyAsync(() -> {
                    // スレッドの詳細をダンプ
                    Thread current = Thread.currentThread();
                    System.out.printf("City=%s, Thread=%s, isVirtual=%s%n",
                        city, current, current.isVirtual());
                    return weatherApiClient.getByCity(city, "metric", apiKey);
                }, executor))
                .toList();

            List<WeatherApiClient.WeatherResponse> responses = futures.stream()
                .map(CompletableFuture::join)
                .toList();

            return responses.stream()
                .<WeatherStatus>map(res -> switch (res) {
                    case WeatherApiClient.WeatherResponse(var main, var wind, var name) when wind.speed() > 10.0
                        -> new WeatherStatus.Storm(wind.speed(), 0.0);
                    default -> new WeatherStatus.Clear(res.main().temp());
                })
                .toList();
        }
    }
}
