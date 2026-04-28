package io.github.festproject.domain.model;

/**
 * 天気情報を表すシールドインターフェース
 */
public sealed interface WeatherStatus {
    /**
     * 晴れの天気情報を表すレコード
     * @param temperature 気温
     */
    record Clear(double temperature) implements WeatherStatus {}

    /**
     * 嵐の天気情報を表すレコード
     * @param windSpeed 風速
     * @param precipitation 降水量
     */
    record Storm(double windSpeed, double precipitation) implements WeatherStatus {}

    /**
     * 例外情報を表すレコード
     * @param alertMessage 警告メッセージ
     */
    record Extreme(String alertMessage) implements WeatherStatus {}
}
