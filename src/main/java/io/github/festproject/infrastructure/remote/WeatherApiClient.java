package io.github.festproject.infrastructure.remote;

import org.eclipse.microprofile.rest.client.inject.RegisterRestClient;

import jakarta.ws.rs.GET;
import jakarta.ws.rs.Path;
import jakarta.ws.rs.QueryParam;

/**
 * OpenWeatherMap APIを呼び出すためのRESTクライアントインターフェース
 */
@RegisterRestClient(configKey = "weather-api")
public interface WeatherApiClient {

    /**
     * 都市名を指定して天気情報を取得するメソッド
     * @param city 都市名
     * @param units 温度の単位（例: "metric"）
     * @param apiKey APIキー
     * @return OpenWeatherMap APIのレスポンスを表すWeatherResponseオブジェクト
     */
    @GET
    @Path("/data/2.5/weather")
    WeatherResponse getByCity(
        @QueryParam("q") String city,
        @QueryParam("units") String units,
        @QueryParam("appid") String apiKey
    );

    /**
     * OpenWeatherMap APIのレスポンスを表すレコードクラス
     *
     * @param main 温度などの主要な気象情報
     * @param wind 風速などの風に関する情報
     * @param name 都市名
     */
    public record WeatherResponse(Main main, Wind wind, String name) {
        public record Main(double temp) {}
        public record Wind(double speed) {}
    }
}
