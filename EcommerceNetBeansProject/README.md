# JavaShop - E-Commerce Application for NetBeans

A simple Java Swing e-commerce desktop application.  
It includes login, product browsing, cart management, checkout, and order confirmation.

## Features

- User login
- Product catalog
- Add products to cart
- View shopping cart
- Remove cart items
- Calculate cart total
- Place order
- Generate order ID
- Reduce product stock after purchase
- Refresh product stock

## Demo Login Details

| Username | Password |
|---|---|
| admin | admin123 |
| customer | customer123 |

## How to Run in NetBeans

1. Open NetBeans.
2. Select **File > Open Project**.
3. Choose the `EcommerceNetBeansProject` folder.
4. Click **Open Project**.
5. Right-click the project and select **Run**.
6. Use the demo login credentials above.

## Project Structure

```text
EcommerceNetBeansProject/
├── nbproject/
├── src/
│   └── ecommerceapp/
│       ├── EcommerceApp.java
│       ├── model/
│       ├── data/
│       ├── service/
│       └── ui/
├── manifest.mf
└── README.md
```

## Main Java Concepts Used

- Classes and objects
- Constructors
- Encapsulation using private fields and getters
- ArrayList and HashMap collections
- Java Swing GUI
- Event handling with ActionListener
- Exception handling
- String formatting
- Object references
- Modular package structure

## Future Improvements

- Connect to MySQL using JDBC
- Add password hashing and persistent account storage
- Add product images
- Add payment gateway integration
- Persist products and orders in a database
