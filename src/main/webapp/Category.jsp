
<%@ page language="java"
    contentType="text/html; charset=UTF-8"
    pageEncoding="UTF-8" %>

<%@ taglib prefix="my" tagdir="/WEB-INF/tags" %>

<!DOCTYPE html>
<html lang="fr">
<head>
    <meta charset="UTF-8">
    <title>Liste des catégories</title>

    <style>
        body {
            font-family: Arial, sans-serif;
            padding: 20px;
            background: #f5f6fa;
        }

        .container {
            background: white;
            padding: 25px;
            border-radius: 8px;
        }

        ul {
            list-style-type: disc;
            padding-left: 30px;
        }

        li {
            margin: 10px 0;
        }

        strong {
            color: #263445;
        }

        li span {
            color: #777;
            font-size: 13px;
        }
    </style>
</head>

<body>

<div class="container">

    <h2>Liste des catégories</h2>

    <ul>
        <my:categoryItem category="${racine}"/>
    </ul>

</div>

</body>
</html>
