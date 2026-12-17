package weatherService;

import io.restassured.response.Response;

/**
 * A wrapper class to operate with various types of Response object
 *
 * @param <T>
 */
public class RestResponse<T> implements RestResponseInt<T> {
    private final Class<T> dataClass;
    private final Response response;
    private Exception e;

    public RestResponse(Class<T> t, Response response) {
        if (t == null) {
            throw new IllegalArgumentException("Response class must not be null.");
        }

        if (response == null) {
            throw new IllegalArgumentException("Response must not be null.");
        }

        this.dataClass = t;
        this.response = response;
    }

    public String getContent() {
        return response.getBody().asString();
    }

    public int getStatusCode() {
        return response.getStatusCode();
    }

    public boolean isSuccessful() {
        int code = response.getStatusCode();
        return code >= 200 && code < 300;
    }

    public String getStatusDescription() {
        return response.getStatusLine();
    }

    public Response getResponse() {
        return response;
    }

    public T getBody() {
        try {
            return response.getBody().as(dataClass);
        } catch (Exception e) {
            this.e = e;
            throw new RuntimeException(
                    "Failed to deserialize API response. HTTP status: "
                            + response.getStatusCode(),
                    e
            );
        }
    }

    public Exception getException() {
        return e;
    }
}
