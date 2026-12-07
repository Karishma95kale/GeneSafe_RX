# Fix CSV Loading Error and Tomcat Deployment

## Steps to complete:
- [x] Step 1: Robustify CSVLoader.java with per-row try-catch and logging for malformed lines
- [x] Step 2: Add loadPatients method to CSVLoader.java 
- [x] Step 3: Update Main.java to use relative "data/" paths
- [x] Step 4: Copy data CSVs to webcontent/data/ for servlet access
- [x] Step 5: Add error handling and logging to RiskServlet.java path resolution
- [x] Step 6: Recompile all .java files
- [x] Step 7: Test java -cp src Main
- [x] Step 8: Fix Tomcat permissions or path (stop server, rm -rf ~/Downloads/webapps/DrugResponseProject)
- [x] Step 9: Test servlet deployment

