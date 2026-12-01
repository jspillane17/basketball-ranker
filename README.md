This Java program will pull data from a 
basketball related API and create a ranking of 
NBA players using the statistics.

The API I used is bigballsdata.com. This website 
allows me to make calls to retrieve player names 
and stats to be used to calculate a score. I 
found the necessary URL from the website, and 
implemented it in my code to take a variable.
I fetch and read the API responses, convert 
them intoJSONObjects, and then get the id or 
statistic I need. I use these statistics in a 
formula which gives each player a score, and 
update a top ten list accordingly.

I used Java for this project, a text file to 
store player names, and IntelliJ to run the code 
and create an environmental variable for my API
key. The API is bigballsdata.com.

TO USE:
In order to run the code, you will need an API
key. Create a free one from bigballsdata.com for 
basketball. Implement it as an environmental 
variable named "API_KEY" for the code to be able 
to use it. The code will create a top ten list 
based off of current data after running. If you'd 
like, edit players.txt to change the players the 
list considers.

Walkthrough:
https://github.com/jspillane17/basketball-ranker
