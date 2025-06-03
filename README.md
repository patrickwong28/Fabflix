# CS 122B Project 1

## Video Links: 
### Project 1 Video: https://www.youtube.com/watch?v=jT-qqujZZYg
### Project 2 Video: https://www.youtube.com/watch?v=w5neR3bFtb0
### Project 3 Video: https://www.youtube.com/watch?v=f20Fn95C5z8
### Project 4 Video: https://www.youtube.com/watch?v=X1_u2Iaug9Q

- ## Connection Pooling
  - #### Include the filename/path of all code/configuration files in GitHub of using JDBC Connection Pooling.
    - WebContent/META-INF/context.xml
    - WebContent/WEB-INF/web.xml
    - Every servlet in "src/" directory that uses a db connection and prepared statements
      - src/movies.SearchServlet
      - src/movies.SingleMovieServlet
      - src/movies.SingleStarServlet
      - src/movies.PlaceOrderServlet
      - src/movies.MovieListServlet
      - src/login.LoginServlet
      - src/movies.getAllGenresServlet

  - #### Explain how Connection Pooling is utilized in the Fabflix code.
    - Instead of creating a new db connection every time we require the database, we create a pool or a collection of 
      open connections ahead of time and reuse these connections. Whenever we are done using a connection, instead of
      closing it, it returns that connection to our pool.
  - #### Explain how Connection Pooling works with two backend SQL.
    - Normally, if we have two backend SQL, we would have separate pools for both dbs. However, in our case we technically
      are still functioning off one database as the slave instance is just replicating off of the master instance MySQL db.
      Even though we are only functioning off one database, we still implement two connection pools. One for our read requests
      and one for our write requests. Whenever we use the "read" connection, we will use a connection from the read db pool
      and when we use the "write" connection, we will use a connection from the write db pool.

- ## Master/Slave
  - #### Include the filename/path of all code/configuration files in GitHub of routing queries to Master/Slave SQL.
    - WebContent/META-INF/context.xml
    - WebContent/WEB-INF/web.xml
    - Also modified 000-default.conf but not in repo
    - Every servlet in "src/" directory that uses a db connection which is initialized in the "init" function
      - src/movies.SearchServlet
      - src/movies.SingleMovieServlet
      - src/movies.SingleStarServlet
      - src/movies.PlaceOrderServlet
      - src/movies.MovieListServlet
      - src/login.LoginServlet
      - src/movies.getAllGenresServlet
  - #### How read/write requests were routed to Master/Slave SQL?
    - We created two separate db connections in web.xml and context.xml, one called "jdbc/moviedb-read" and one called "jdbc/moviedb-write".
      In terms of the URLS, we modified them based on whether it was on the slave instance or the master instance:
      - Master Instance
        - "moviedb-read" uses its own ip (localhost)
        - "moviedb-write" uses its own ip (localhost)
      - Slave Instance
        - "moviedb-read" uses its own ip (localhost)
        - "moviedb-write" uses the master private ip (aws private ip)
    - By doing so, we allow  both the slave/master to process read requests while only allowing the master instance to process
      write requests.

## Contributions

## Justin Jue:
### Project 1
- Create movies.MovieListServlet and Movie list page (now the index.html page)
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
### Project 3
- Implement Task #2 (Adding HTTPS)
- Implement Task #3 (Use PreparedStatements)
- Implement Task #5 (Implement Dashboard using Stored Procedure)
- Implement part of Task #6 (Collaboration) (Importing large XML data files into Fabflix Database)
### Project 4
- Implement Task #2 (JDBC Connection Pooling)
- Implement Task #3 (MySQL Master-Slave Replication)
- Implement Task #4 Scaling Fabflix with a cluster of MySQL/Tomcat and a load balancer
## Patrick Wong:
### Project 1
- Create movies.SingleMovieServlet Page
- Create movies.SingleStarServlet Page
- Add navbar hyperlink to go back to homepage
### Project 2
- Implement all of Task #1 (Implement the Login Page)
- Implement part of Task #4 (Implement the Shopping Cart)
  - Shopping Cart Page (Collaboration)
  - Session management
  - Cart Servlet (Get, Add, Remove, Delete Functionality)
### Project 3
- Implement Task #1 (Adding reCAPTCHA)
- Implement Task #4 (Encrypted Password)
- Implement part of Task #6 (Collaboration) (Importing large XML data files into Fabflix Database)
### Project 4
- Implement Task #1 (Improving the Fabflix by Full-text Search and Autocomplete)
