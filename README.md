# CS 122B Project 1

## Video Links: 
### Project 1 Video: https://www.youtube.com/watch?v=jT-qqujZZYg
### Project 2 Video: https://www.youtube.com/watch?v=w5neR3bFtb0

## Substring matching
    Top of query...
    searchQuery += "WHERE M.title LIKE CONCAT('%', ?, '%') ";
    searchQuery += "AND M.director LIKE CONCAT('%', ?, '%') ";
    searchQuery += "AND S.name LIKE CONCAT('%', ?, '%') ";
    Rest of query...
- For the substring matching, we used "LIKE CONCAT(%, ?, %)
- This is because LIKE will check the string for a given substring and %?% means that the given 
substring can appear anywhere im our string
## Contributions

## Justin Jue:
### Project 1
- Create MovieListServlet and Movie list page (now the index.html page)
- Set up and deploy AWS EC2 Instance
### Project 2
- Implement all of Task #2 (Imeplement main page (with  Search and Browse))
- Implement all of Task #3 (Extend Priject 1)
- Implement part of Task #4 (Implement the Shopping Cart)
  - Shopping Cart Page (Collaboration)
  - Payment Page
  - Place Order Servlet
  - Add to Shopping Cart Button
  - Checkout Button
## Patrick Wong:
### Project 1
- Create SingleMovieServlet Page
- Create SingleStarServlet Page
- Add navbar hyperlink to go back to homepage
### Project 2
- Implment all of Task #1 (Implement the Login Page)
- Implement part of Task #4 (Implement the Shopping Cart)
  - Shopping Cart Page (Collaboration)
  - Session management
  - Cart Servlet (Get, Add, Remove, Delete Functionality)
