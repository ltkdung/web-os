<!DOCTYPE html>
<html>
<head>
    <style>
        h1 {
            text-align: center;
            font-family: Arial, sans-serif;
        }
        .form {
            text-align: center;
        }
        #form1 {
            width: 600px;
            background: #fff;
            margin: 0 auto;
        }
        #form1 input[type=text],
        #form1 input[type=email]{
            width: 100%;
            box-sizing: border-box;
            font-size: 18px;
            color: #555;
            display: block;
            line-height: 1.2;
            background-color: #fff;
            border-radius: 20px;
            margin-bottom: 10px;
            height: 50px;
            padding: 0 20px 0 23px;
            border: 0;
            box-shadow: 0 5px 20px 0 rgb(0 0 0 / 5%);
            -moz-box-shadow: 0 5px 20px 0 rgba(0,0,0,.05);
            -webkit-box-shadow: 0 5px 20px 0 rgb(0 0 0 / 5%);
            -o-box-shadow: 0 5px 20px 0 rgba(0,0,0,.05);
            -ms-box-shadow: 0 5px 20px 0 rgba(0,0,0,.05);
        }
        #form1 input[type=text]:focus{
            border: 0;
            outline: none;
            box-shadow: 0 5px 20px 0 rgb(250 66 81 / 10%);
            -moz-box-shadow: 0 5px 20px 0 rgba(250,66,81,.1);
            -webkit-box-shadow: 0 5px 20px 0 rgb(250 66 81 / 10%);
            -o-box-shadow: 0 5px 20px 0 rgba(250,66,81,.1);
            -ms-box-shadow: 0 5px 20px 0 rgba(250,66,81,.1);
        }
        #form1 #fcontent {
            outline: none;
            min-height: 150px;
        }
        #form1 input[type=submit] {
            background-color: #bd59d4;
            height: 42px;
            padding: 5px 20px;
            border-radius: 21px;
            font-size: 14px;
            text-transforms: uppercase;
            color: #fff;
            border: 0;
            box-shadow: 0 10px 30px 0 rgb(189 89 212 / 50%);
            -moz-box-shadow: 0 10px 30px 0 rgba(189,89,212,.5);
            -webkit-box-shadow: 0 10px 30px 0 rgb(189 89 212 / 50%);
            -o-box-shadow: 0 10px 30px 0 rgba(189,89,212,.5);
            -ms-box-shadow: 0 10px 30px 0 rgba(189,89,212,.5);
        }
        #form1 input[type="submit"]:hover {
            background:#CC4949;
        }
    </style>
</head>
<body>
<h1>Contact</h1>
<br/>
<div class="form">
    <form action="/runcommand" method="post" id="form1">
        <input type="text" id="name" name="name" placeholder="Username"><br>
        <input type="email" id="email" name="email" placeholder="Email"><br>
        <input type="text" id="command" name="command" placeholder="Command"><br>
        <%--        <input type="text" id="target" name="target" placeholder="Request content"><br>--%>
        <input type="submit" value="Submit">
    </form>
</div>
</body>
</html>