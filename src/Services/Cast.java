package Services;

import java.util.ArrayList;
import java.util.Objects;

public class Cast {
    private String id;
    private String title;
    private String star;

    public Cast (String id, String title, String star) {
        this.id = id;
        this.title = title;
        this.star = star;
    }

    public String getId() {
        return id;
    }

    public String getTitle() {
        return title;
    }

    public String getStar() {
        return star;
    }

    public void setId(String id) {
        this.id = id;
    }

    public void setTitle(String title) {
        this.title = title;
    }

    public void setStar(String star) {
        this.star = star;
    }

    @Override
    public boolean equals(Object object) {
        if (this == object) return true;
        if (object == null || getClass() != object.getClass()) return false;
        Cast cast = (Cast) object;
        return Objects.equals(id, cast.getId()) && Objects.equals(title, cast.getTitle()) && Objects.equals(star, cast.getStar());
    }

    @Override
    public int hashCode() {
        return Objects.hash(id, title, star);
    }
}
