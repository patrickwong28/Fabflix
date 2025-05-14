# CS 122B Project 1

## Video Links: 
### Project 1 Video: https://www.youtube.com/watch?v=jT-qqujZZYg
### Project 2 Video: https://www.youtube.com/watch?v=w5neR3bFtb0
### Project 3 Video: https://www.youtube.com/watch?v=f20Fn95C5z8

## Stored Procedure
- Stored Procedure is located in the stored-procedure.sql file

## Prepared Statements
- List of Files that contain Prepared Statements:
  - SearchServlet
  - SingleMovieServlet
  - SingleStarServlet
  - PlaceOrderServlet
  - MovieListServlet
  - LoginServlet
  - GetAllGenresServlet
  - UpdateSecurePassword
  - InsertEmployeeWithEncryption
  - InsertDatabase
## Parsing Optimizations
1. Instead of individually executing SQL statements, the load portion of the process could execute batches of 100 for quicker insertion. For new entities and relationships that we parsed in the XML files, the number exceeded 10,000, so batch insertions helped in improving the insertion times.


2. Turning off foreign key checks reduces the amount of overhead when inserting new entries to the relationship tables. This optimization improved the insertions times for the stars_in_movies tables because there were approximately 46,000 new entries after parsing and cleaning the data.

## Inconsistent Data Reports
- Inconsistent data reports can be found in the "logs" file in the root directory.
- There should be two of them total



## Contributions

## Justin Jue:
### Project 1
- Create MovieListServlet and Movie list page (now the index.html page)
- Set up and deploy AWS EC2 Instance
### Project 2
- Implement all of Task #2 (Imeplement main page (with  Search and Browse))
- Implement all of Task #3 (Extend Project 1)
- Implement part of Task #4 (Implement the Shopping Cart)
  - Shopping Cart Page (Collaboration)
  - Payment Page
  - Place Order Servlet
  - Add to Shopping Cart Button
  - Checkout Button
## Project 3
- Implement Task #2 (Adding HTTPS)
- Implement Task #3 (Use PreparedStatements)
- Implement Task #5 (Implement Dashboard using Stored Procedure)
- Implement part of Task #6 (Collaboration) (Importing large XML data files into Fabflix Database)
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
### Project 3
- Implement Task #1 (Adding reCAPTCHA)
- Implement Task #4 (Encrypted Password)
- Implement part of Task #6 (Collaboration) (Importing large XML data files into Fabflix Database)
