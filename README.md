# Waste-Delivery-Management-System
Waste Management System where users login/signup to submit wastes or view submissions.  Provides two other roles: Collector role: view all pending waste with distances, collect items.  Admin role: view all households, collectors, reports. Uses SQL database to store data

Instructions:
1) Install MySQL Workbench
2) Create your database
3) Create these tables (on netbeans)
//RESIDENTS table
CREATE TABLE RESIDENTS (
    HOUSE_ID INT PRIMARY KEY,
    NAME VARCHAR(55) NOT NULL,
    SURNAME VARCHAR(55) NOT NULL,
    CONTACT_NUMBER VARCHAR(15) NOT NULL UNIQUE,
    ADDRESS VARCHAR(500) NOT NULL,
    PASSWORD VARCHAR(50) NOT NULL
);

//COLLECTOR table
CREATE TABLE COLLECTOR (
    COLLECTOR_ID INT PRIMARY KEY,
    NAME VARCHAR(55) NOT NULL,
    AREA VARCHAR(100) NOT NULL,
    PASSWORD VARCHAR(50) NOT NULL
);

//ITEMS table
CREATE TABLE ITEMS (
    ITEM_ID INT AUTO_INCREMENT PRIMARY KEY,
    HOUSE_ID INT NOT NULL,
    WASTE_NAME VARCHAR(100) NOT NULL,
    WASTE_TYPE VARCHAR(20) NOT NULL,
    WEIGHT DOUBLE NOT NULL,
    IS_COLLECTED BOOLEAN DEFAULT FALSE,
    COLLECTED_BY INT NULL,
    ENTRY_DATE TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    FOREIGN KEY (HOUSE_ID) REFERENCES RESIDENTS(HOUSE_ID) ON DELETE CASCADE,
    FOREIGN KEY (COLLECTED_BY) REFERENCES COLLECTOR(COLLECTOR_ID)
);

4) Open a netbeans and create a new project using JAR
5) Add your connector( https://dev.mysql.com/downloads/connector/j/)  
6) Run program
