package common.Models;

public class Item {
    private String movieId;
    private int quantity;

    public Item(String movieId, int quantity) {
        this.movieId = movieId;
        this.quantity = quantity;
    }

    public String getMovieId() {
        return this.movieId;
    }

    public void setMovieId(String movieId) {
        this.movieId = movieId;
    }

    public int getQuantity() {
        return this.quantity;
    }

    public void setQuantity(int quantity) {
        this.quantity = quantity;
    }

    public void decrementQuantity() {
        this.quantity--;
    }

    public void increaseQuantity() {
        this.quantity++;
    }
}