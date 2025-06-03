package movies;

import common.Models.Item;
import com.google.gson.JsonArray;
import com.google.gson.JsonObject;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;

import java.io.IOException;
import java.util.HashMap;

@WebServlet(name = "movies.CartServlet", urlPatterns = "/api/cart")
public class CartServlet extends HttpServlet {
    private static final long serialVersionUID = 2L;

    /**
     * @see HttpServlet#doGet(HttpServletRequest request, HttpServletResponse
     * response)
     */
    protected void doGet(HttpServletRequest request, HttpServletResponse response) throws IOException {
        response.setContentType("response/json");

        try {
            HttpSession session = request.getSession(false);        // Retrieve the session if it exists

            if (session == null) return;
            HashMap<String, Item> shoppingCart = (HashMap<String, Item>) session.getAttribute("shoppingCart");
            if (shoppingCart == null) shoppingCart = new HashMap<>();

            // JSON object to return
            JsonArray shoppingCartArray = new JsonArray();

            for (String key : shoppingCart.keySet()) {
                Item item = shoppingCart.get(key);
                JsonObject cartItem = new JsonObject();

                cartItem.addProperty("movieId", item.getMovieId());
                cartItem.addProperty("title", key);
                cartItem.addProperty("count", item.getQuantity());
                shoppingCartArray.add(cartItem);
            }

            System.out.println("Successfully gathered shopping cart.");
            System.out.println(shoppingCartArray);

            response.getWriter().write(shoppingCartArray.toString());
            response.setStatus(HttpServletResponse.SC_OK);
        } catch (Exception e) {
            JsonObject jsonObject = new JsonObject();
            jsonObject.addProperty("errorMessage", e.getMessage());
            response.getWriter().write(jsonObject.toString());
            response.setStatus(HttpServletResponse.SC_INTERNAL_SERVER_ERROR); // status 500
        } finally {
            response.getWriter().close();
        }
    }

    protected void doPost(HttpServletRequest request, HttpServletResponse response) throws IOException {
        response.setContentType("response/json");

        try {
            String title = request.getParameter("title");
            String movieId = request.getParameter("movieId");
            String action = request.getParameter("action");
            HttpSession session = request.getSession(false);

            if (session == null) return;

            HashMap<String, Item> shoppingCart = (HashMap<String, Item>) session.getAttribute("shoppingCart");
            if (shoppingCart == null) {
                shoppingCart = new HashMap<>();
                session.setAttribute("shoppingCart", shoppingCart);
            }

            if (action.equals("add")){
                synchronized (shoppingCart) {
                    if (!shoppingCart.containsKey(title)) {
                        shoppingCart.put(title, new Item(movieId, 1));
                    }
                    else {
                        shoppingCart.get(title).increaseQuantity();
                    }
                }
            }
            else if (action.equals("remove")) {
                synchronized (shoppingCart) {
                    if (shoppingCart.containsKey(title)) {
                        shoppingCart.get(title).decrementQuantity();
                        if (shoppingCart.get(title).getQuantity() <= 0) {
                            shoppingCart.remove(title);
                        }
                    }
                }
            }
            else if (action.equals("delete")) {
                synchronized (shoppingCart) {
                    shoppingCart.remove(title);
                }
            }

            session.setAttribute("shoppingCart", shoppingCart);

            // JSON object to return
            JsonArray shoppingCartArray = new JsonArray();
            for (String key : shoppingCart.keySet()) {
                Item item = shoppingCart.get(key);
                JsonObject cartItem = new JsonObject();

                cartItem.addProperty("movieId", item.getMovieId());
                cartItem.addProperty("title", key);
                cartItem.addProperty("count", item.getQuantity());
                shoppingCartArray.add(cartItem);
            }
            System.out.println("Successfully added: ");
            System.out.println(shoppingCartArray);

            response.getWriter().write(shoppingCartArray.toString());
            response.setStatus(HttpServletResponse.SC_OK);
        } catch (Exception e) {
            JsonObject jsonObject = new JsonObject();
            jsonObject.addProperty("errorMessage", e.getMessage());
            response.getWriter().write(jsonObject.toString());
            response.setStatus(HttpServletResponse.SC_INTERNAL_SERVER_ERROR); // status 500
        } finally {
            response.getWriter().close();
        }
    }
}