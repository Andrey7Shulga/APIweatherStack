package weatherService;

import config.WeatherstackConfig;
import io.restassured.filter.Filter;
import io.restassured.builder.RequestSpecBuilder;
import io.restassured.filter.log.RequestLoggingFilter;
import io.restassured.filter.log.ResponseLoggingFilter;
import io.restassured.http.ContentType;
import io.restassured.specification.RequestSpecification;
import filters.SafeLoggingPrintStream;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import java.util.Arrays;

public class RequestSpec {

    private static final Logger log =
            LoggerFactory.getLogger(RequestSpec.class);

    public static RequestSpecification baseRequestSpecJson(WeatherstackConfig config) {
        log.debug("BASE_URI: {}", config.getBaseUri());
        log.debug("APP_HEADER: {}", config.getAcceptHeader());

        return baseRequestSpecJson(config, new Filter[0]);
    }

    public static RequestSpecification baseRequestSpecJson(
            WeatherstackConfig config,
            Filter... additionalFilters
    ) {

        RequestSpecBuilder builder = new RequestSpecBuilder()
                .setRelaxedHTTPSValidation()
                .setContentType(ContentType.JSON)
                .setBaseUri(config.getBaseUri())
                .addHeader("accept", config.getAcceptHeader())
                .addFilter(new ResponseLoggingFilter(
                        SafeLoggingPrintStream.getInstance()))
                .addFilter(new RequestLoggingFilter(
                        SafeLoggingPrintStream.getInstance()));

        Arrays.stream(additionalFilters)
                .forEach(builder::addFilter);

        return builder.build();
    }
}
