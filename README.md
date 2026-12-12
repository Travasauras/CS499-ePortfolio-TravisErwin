<h1 align="center">Travis Erwin ePortfolio</h1>

---

<h2 align="center">CS-499 Computer Science Capstone</h2>

---

<p align="center">
  <a href="#code-review">Code Review</a> |
  <a href="#software-design-and-engineering-enhancement">Software Engineering Enhancement</a> |
  <a href="#algorithms-and-data-structures-enhancement">Algorithms & Data Structures Enhancement</a> |
  <a href="#database-enhancement">Databases Enhancment</a> |
  <a href="#professional-self-assessment">Self-Assessment</a> 
</p>

---
---

## About the Project

### Weight Tracker 4000

Weight Tracker 4000 is an Android mobile application I developed
during CS-360 Mobile Architecture and Programming at SNHU.

The application uses Java and SQLite to manage user accounts,
track weight measurements, and monitor weight goals.

For my CS-499 capstone, I plan to enhance the application's
software design by adding more features like calorie trackers and a weight loss/gain trend graph.  I will implement algorithms a data sorting algorithm to sort the data and return it as something interpretable by the user, and upgrade the database by adding new tables and expanding the current CRUD operations to support calorie tracking and weight history analysis.
functionality.

**Original Project:** [Weight Tracker 4000 - CS-360](https://github.com/Travasauras/Weight-Tracking-Android-App-)
---

## Code Review



---

## Software Design and Engineering Enhancement 

### Brief description of the artifact.
The artifact I am enhancing for this milestone is the WeightTracker 4000, which was my final project for CS360. It is a simple app where a user can create a profile, opt in for SMS notifications, set a goal weight, and track daily weights until they meet their goal in which the app will send a congratulatory text message once the goal is met.  My completed project was committed June 26, 2026. 

### Justifying the inclusion of the artifact.
I felt this app would be a great project to enhance for all three enhancements.  It was one of the few wholly original apps created in this CS program, it included space for improvements in all three areas of enhancements, and once it is completed, it would be a great addition to my GitHub when showcasing projects to potential employers. 

This enhancement showcases my skills in object-oriented programming by adding WeightEntry and CalorieEntry classes to replace passing database Cursor objects between screens. This helps separate the data models from the database logic, making the code easier to read, maintain, and expand upon. I also demonstrated UI/UX design by adding a main menu, trends page, and calorie entry page. The main menu provides a central location for navigating the application, the trends page allows users to visualize their weight progress, and the calorie entry page expands the original application's functionality beyond just tracking weight. Adding these screens also required restructuring the application's navigation and overall architecture to accommodate the new features. Finally, I demonstrated my understanding of unit testing by creating 16 unit tests for the InputValidator class to test valid and invalid inputs, boundary conditions, and error handling.

There were a few bugs that managed to make it into the final build for CS360.  Entering a “.” into the weights would crash the app, validation now rejects it and no crash happens.  A database upgrade would delete all user data, now it keeps it. When going back from the main screen to the login, your credentials were still filled in, those no longer are filled in.  And the new features like a calorie tracker, trends page, and logout button add value to the application. 

### Did I meet the course outcomes I planned to meet?
For the most part, I would say I met the course outcomes that I originally planned for this enhancement.  My goal was to demonstrate at least outcomes 3 and 4.  I redesigned the application, improved its navigation, and implemented new features while restructuring parts of the original code.  These improvements demonstrate my ability to design and evaluate computing solutions while managing the development of a more complex application. 
I also demonstrated my ability to use well-founded techniques, skills, and tools to improve the quality and value of the product.  Refactoring the application to use dedicated data model classes, implementing input validation, and creating unit tests helped make the application more reliable and maintainable.  Adding a main menu, calorie tracker, and trends page adds more quality and value to the project as well. 

I think I may have also accomplished course outcome one by pushing this project to a GitHub repo.  Having this version available on GitHub creates an environment for collaboration by allowing other developers to clone the repository, create their own branches, and submit pull requests. As the project lead, I can then review their contributions before merging them into the main branch.

### Reflection on the process of enhancing and modifying.
Having a plan and a slight review of the code certainly helped, but the moment I went to work on the project, imposter syndrome began to set in, and I felt lost just staring at the project for a solid amount of time considering my first moves.  I wonder if this is common for all SWEs.  I always feel like this when starting a new project or revisiting a project that I haven’t been consistently working on, especially when practicing LeetCode, but once I begin working on the project things start to fall into place, I feel comfortable and confident in the work I am doing, and most of my time is looking up syntax of how my plan should be written out in the language I am using at the time. 

I learned that if I just stick to my plan and find a good starting point, the work begins to fall into place easily. I also learned that keeping the code organized is very helpful as you grow the project.
The main challenge I suppose was going back to developing an Android app as well as coding in Java.  Most of the work I have been doing lately at my job has been web app and iOS development, so going back to another tech stack can have anyone feeling a bit lost at first. 

---

## Algorithms and Data Structures Enhancement

### Brief description of the artifact 
For the DSA enhancement, I have decided to continue working on the weight tracking app from CS360 created on June 26, 2026.  Initially there were no data sorting algorithms or a need for them in the application.  During the milestone two upgrades I included a trend chart to display the user’s weight journey on a graph, but at the time it was not functional.  For the trend chart to work properly, there was a need to build out a data sorting class for taking logged weights, sorting them by date in ascending order, being able to sort logged weights by a time interval, calculating average weights, and calculating weight changes.  

### Justifying the inclusion of artifact.  What specific components showcase my skills and abilities in algorithms and data structure?  How was it improved?
I chose the Weight Tracker 4000 because I felt it was a great application for me to showcase skills in all three enhancement categories, allowing me to build out a very complete and well-rounded application that someone may like to use in their own day to day life.  
The WeightTrendAnalyzer class contains several algorithms that sort, filter, and analyze weight entries.  The most important component was creating a sorting algorithm that converts the stored dates into LocalDate objects so they can be compared and sorted chronologically in ascending order.  When the records are sorted the application can use the order to filter records by weekly, monthly, and yearly intervals.  It can also calculate average weights, determine weight changes, and identify trends using linear regression.  The regression algorithm calculates the general direction of a user’s weight over time. 
Users can also page backward and forward through past weeks, months, and years on the line graph.  With the records only being sorted once, each page change only filters the existing list rather than querying the database again. 
I also created a WeekGrouper class to organize weight and calorie entries into collapsible week tabs to keep the scrollable table from becoming overpopulated and adding some manageability to it when looking at past entries.  The algorithm processes already sorted records to display the most recent week of entries first and all records from previous weeks in an organized collapsed set. 
With these upgrades, I needed a way to present the data as a visually pleasing line graph, so I added the MPAndroidChart library as a dependency. Its LineChart class allowed me to take the sorted data and the calculated trend line and plot them with my drawChart() method, without having to create my own chart drawing class from scratch.
These upgrades are an important improvement to the app and add value for the user.  Users can now view their weight progress in the form of a line graph with weekly, monthly, and yearly views, along with a trendline to help visualize the entire weight loss journey. 

### Did I meet the course outcomes I planned to meet with this enhancement?  Are my plans updated?
Originally, I had planned to meet outcomes three and four, and I believe I successfully met both. Outcome three is designing and evaluating computing solutions using algorithmic principles and computer science practices while managing design trade-offs.  I demonstrated this by implementing sorting, filtering, grouping, and regression algorithms.  I also considered the time complexity.  The initial sorting operation has a time complexity of O(n log n), while filtering and grouping the already sorted records can be accomplished in O(n) time, allowing the application to efficiently process large amounts of data.  
Course outcome four is using innovative techniques, skills, and tools to deliver value to the user.  This was accomplished by transforming the application’s stored data into useful visual information.  I used the MPAndroidChart library to create an interactive line graph that allows users to check out their progress over different time intervals. 
I needed to update my original plan for this enhancement by adding a DemoDataSeeder class so reviewers can see how the final product looks with a profile with two years of weight and calorie entries.  After seeing the weight and calorie chart filled with two years of data, I felt it necessary to create the WeekGrouper class to keep the data tables manageable to a user.
0
### Reflection on the process of enhancing and modifying the artifact.
I went into this week thinking that it would be the easiest enhancement but once I finished my upgrades, I realized it may turn out to be the hardest.  Building out the sorting algorithms wasn’t quite the difficult part, but rather seeing what was needed to seed a database for testing purposes and discovering the new upgrades that were needed once I saw the application from a profile with two years of data in it. 
When I first viewed the yearly chart with daily entries, plotting every single entry made the graph look incredibly cluttered and difficult to read.  I changed the yearly view to display up to 52 weekly averages instead. This showed me that how the data is presented may be just as important, if not more important as calculating the data correctly.  Seeding the data with two years of data was a great way to gain foresight into how this app would look in the future for a potential user, allowing me to consider changes I had not before. 
Overall, this milestone gave me great insight into problems software engineers face on a daily basis, and offered me a chance to show my abilities in overcoming these problems to create a functional product after being given a specific area to enhance. 


---

## Database Enhancement

---

## Professional Self-Assessment

---
