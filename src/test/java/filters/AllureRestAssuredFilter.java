
package filters;

import io.qameta.allure.Allure;
import io.restassured.filter.Filter;
import io.restassured.filter.FilterContext;
import io.restassured.specification.FilterableRequestSpecification;
import io.restassured.specification.FilterableResponseSpecification;
import io.restassured.response.Response;

import java.net.URLDecoder;
import java.nio.charset.StandardCharsets;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

public class AllureRestAssuredFilter implements Filter {

    private static final Pattern SECRET_PARAMETER = Pattern.compile(
            "(?i)([?&])(access_key|api_key|token|authorization)=([^&\\s]+)"
    );

    @Override
    public Response filter(
            FilterableRequestSpecification requestSpec,
            FilterableResponseSpecification responseSpec,
            FilterContext context) {

        String method = requestSpec.getMethod();
        String originalUri = requestSpec.getURI();

        String safeUri = maskSecrets(originalUri);
        String secret = extractAccessKey(originalUri);

        String requestDetails = String.format(
                "Method: %s%nURL: %s",
                method,
                safeUri
        );

        Allure.addAttachment(
                "HTTP Request",
                "text/plain",
                requestDetails,
                ".txt"
        );

        Response response = context.next(requestSpec, responseSpec);

        String responseBody = response.asPrettyString();

        if (secret != null && !secret.isEmpty()) {
            responseBody = responseBody.replace(secret, "***");
        }

        String responseDetails = String.format(
                "Status code: %d%n%n%s",
                response.statusCode(),
                responseBody
        );

        Allure.addAttachment(
                "HTTP Response",
                "text/plain",
                responseDetails,
                ".txt"
        );

        return response;
    }

    private String maskSecrets(String uri) {
        Matcher matcher = SECRET_PARAMETER.matcher(uri);
        return matcher.replaceAll("$1$2=***");
    }

    private String extractAccessKey(String uri) {
        Matcher matcher = SECRET_PARAMETER.matcher(uri);

        while (matcher.find()) {
            if ("access_key".equalsIgnoreCase(matcher.group(2))) {
                return URLDecoder.decode(
                        matcher.group(3),
                        StandardCharsets.UTF_8
                );
            }
        }

        return null;
    }
}
