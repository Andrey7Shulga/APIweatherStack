package weatherService;

import config.WeatherstackConfig;
import io.restassured.builder.RequestSpecBuilder;
import io.restassured.filter.log.RequestLoggingFilter;
import io.restassured.filter.log.ResponseLoggingFilter;
import io.restassured.http.ContentType;
import io.restassured.specification.RequestSpecification;
import filters.AllureRestAssuredFilter;
import filters.SafeLoggingPrintStream;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public class RequestSpec {

    private static final Logger log =
            LoggerFactory.getLogger(RequestSpec.class);

    public static RequestSpecification baseRequestSpecJson(WeatherstackConfig config) {

        log.debug("BASE_URI: {}", config.getBaseUri());
        log.debug("APP_HEADER: {}", config.getAcceptHeader());

        return new RequestSpecBuilder()
                .setRelaxedHTTPSValidation()
                .setContentType(ContentType.JSON)
                .setBaseUri(config.getBaseUri())
                .addHeader("accept", config.getAcceptHeader())
                .addFilter(new ResponseLoggingFilter(
                        SafeLoggingPrintStream.getInstance()))
                .addFilter(new RequestLoggingFilter(
                        SafeLoggingPrintStream.getInstance()))
                .addFilter(new AllureRestAssuredFilter())
                .build();
    }
}
