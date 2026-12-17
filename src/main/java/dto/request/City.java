
package dto.request;

import java.util.Objects;

public class City {

    private final String name;
    private final String country;
    private final String lat;
    private final String lon;

    public City(String name, String country, String lat, String lon) {
        this.name = name;
        this.country = country;
        this.lat = lat;
        this.lon = lon;
    }

    public String getName() {
        return name;
    }

    public String getCountry() {
        return country;
    }

    public String getLat() {
        return lat;
    }

    public String getLon() {
        return lon;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof City)) return false;

        City city = (City) o;

        return Objects.equals(name, city.name)
                && Objects.equals(country, city.country)
                && Objects.equals(lat, city.lat)
                && Objects.equals(lon, city.lon);
    }

    @Override
    public int hashCode() {
        return Objects.hash(name, country, lat, lon);
    }

    @Override
    public String toString() {
        return "City{" +
                "name='" + name + '\'' +
                ", country='" + country + '\'' +
                ", lat='" + lat + '\'' +
                ", lon='" + lon + '\'' +
                '}';
    }
}
