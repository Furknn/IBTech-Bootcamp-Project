# IBTech-Bootcamp-Project

## Portal website

/portal/MainPage.jsp

/portal/UserLogin.jsp

## Admin website

/admin/AdminPage.jsp

Admin pages require a Tomcat user with the `bootcamp-admin` role. Add one to `conf/tomcat-users.xml`:

```xml
<role rolename="bootcamp-admin"/>
<user username="..." password="..." roles="bootcamp-admin"/>
```

## JDBC Connection

JDBC connection can be configured from manager project at com.bootcamp.manager.BaseManager.java

## DB tables

Database tables can be created by running the sql query inside tables.sql file.
