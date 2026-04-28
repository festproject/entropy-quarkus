package io.github.festproject.presentation;

import java.util.List;

import io.github.festproject.domain.WeatherService;
import io.github.festproject.domain.model.WeatherStatus;
import io.smallrye.common.annotation.RunOnVirtualThread;
import jakarta.inject.Inject;
import jakarta.ws.rs.GET;
import jakarta.ws.rs.Path;
import jakarta.ws.rs.QueryParam;

/**
 * 天気情報を提供するRESTリソースクラス
 */
@Path("/weather")
public class WeatherResource {

    @Inject
    private WeatherService weatherService;

    /**
     * 指定された都市の天気情報を取得するエンドポイント
     * @param cities 都市名のリスト（例: ?cities=Tokyo&cities=NewYork）
     * @return 各都市の天気情報のリスト
     */
    @GET
    @RunOnVirtualThread
    public List<WeatherStatus> getWeather(@QueryParam("cities") List<String> cities) throws Exception {
        return weatherService.getWeatherStatus(cities);
    }
}
