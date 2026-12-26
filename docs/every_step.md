first  build 3 directory frontend , backend , docs
then from sprin intiializer with 4 dependencies i downloaded the zip, and extract into backend folder.

in backend we run backendapplicatio.java , got the asia/calcutta error, correct it byt writing in main a a system.setproperties to thath time.

Then make a folder entity in that create a file patient.java and write all required code to connect with database by using hibernate. which is internally connectedto department.java, queuetoken.java and tokenstatus.java
nowi build a repository folder with patientrepository.java , for code which actually save data and retreve data for that purpose we write an interface, which basically implement automatically at runtimeall of this(save, findById, findAll, delete) by extending jparepository.noneed to write a boiler plate code anymore.
now created 3 repository file in folder, but why 3 differnt not 1 shared, because later there will be requirment of different queries like findbbyphonenumber, findBydepartment etc. by different repositry so we need that different.
now created service folderin this patientservice....we write service annotation to tell spring this class contains business logic and then also add @Autowired for Dependency Injection.
create a register patientmethod, with checup of same phone number if exit in repository then throw error if not then save that new patient in repositry.
Get a patient by id, using optional(that handle a case of empty patient), use also findbyid(from jpa repossitory) then after handlng error,we got the result.
get all patient , return it as list , by using that same method jpa repository provided.
now we create queuetokenservice, and we inject queuetokenrepo, patient and deparment repo too!!
in this we create, createtoken method..with first check patient exist and dpeartment exist.....isyes then we generate thenew token usingmethod.
now we write generatetoken method, for that we use postgres sequence, nextval()method to get unique value for each request implement in queuetokenreposi and connect in this method.
write a getqueuefordepartment using same methd and also get the real query from queuetokenrep where we write a query to ftech data , by department and status. we keep status waiting, coz we really care abou that now.
Now before writing priority engine method, we decide severity weight and aging weight, which could like gave priority to critical severity so multiply by 10, and for aging we make sure waiting time 30+ minute so multiply 0.3 to adjust priority engine not conflicting with severity and priority.
now will calculateprioroty score, to calculate it....not save it.
now the problem for saving priority queue is every queue view triggers up to N database writes(one per waiting) just to keep priority Score fresh.
for this we use Redis, in memory database to store a value and calculate it live and store in redis. postgres stays the "source of truth" but for frequently changing, recalculated priority score lives in redis. we can give back value to podtgres when need but not on every read.
we will add dependencies in pom.xml for redis. and add host and port in application property.
we write redisconfig class to tell spring how data store in redis, as in redis works with key value paires not java objects.
we convert in redisconfig, turning an object into a storable format, like text or bytes it called serialization and reverse of it deserialization.
in get queue for department, we update the Redis in this method.
now in redis we have a priority score but in postgres it is oudated so we periodic sync it.
for that we use new concept @scheduled, so lets sayfor each 30 second the redis value back to postgres.
we add in backendapplication.java, @eablescheduling. we add a @shechedule  method  in service
now we write controller to check with api the redis and other working with postman.
we create controller for patient. now we create a DTO to make sure how incomingJSOn lokks like.
DTO-what comes from outside and goes from inside, The Entity - what actually llives in the database
wecreate dto folder in that we build patientRegistrationRequest.java which tells the way request comes.
We write postmapping using that dto in controller.
now check till here with postman, all good but error message not good so making globalexception message.
make global exception file, in that add restontrolleradvice to handle excpetionand exception method.
Now a create a department service and department conroller.
now crreate similarlytoken create dtop as thisis complex and also queuetoken controller.
now test all with postman and redis.
now create a get patient in patientcontroller.
now make on file deparment prerequisite in entity, to have this idea of (if patient has consultation, then it should completed blood test),if blood test done and no requirment then consultation go. and also before creating queue token we have to check if patient completed all department requirments.
Now in department entity we map backword , so department check the prequisites.
now add departmentprequisitesrepo....after that final queuetokenservice to check whetehr ptient has completed all the perequisites before lettingthem to create token.
In queuetoken repo we create metho for, does this queutoken exist for this exact patient at exactdpeartment with this exact status?.
For Check in prerequistes before creating token we create  amethod in tokenservice.
nowwe  add a controller for department prerequisites,for that we add a method in department service to call that.
now add complete token method in service to complete token in queue token service.
now add complete token service and method.
Now create a logic for calculate for patient waiting time per deparment.
for this we make add avg time in department and getter and setter forit. and for estimated wait minites in queue token we write get and set.
Now for setavg time we make service and controller and also dto, department response to get structured response.
now build the should alert and added in response and controllerand service.
now we will move to spring security.
Understand a JWT, server generates a one time token when user login with data and digital signature, each time user login it just verified the signature.
write staff entity and staff repository to seach whn u login.
now write secruity Config file.
now build staff service file.
Importing dependency in pom file, it automatically inject security in all api. so we use filters.
we add filter in security config to allow particular login.
now make login method for staff service.
currently in login , we returning object but we will generate a token for that we will inbuild dependency of jwt into pom.xml.
now write a login controller logic to return token.
in security we wrtie a filter to read that token and validate it.
test security with tafff login and department api with admin role.
Add secret key in env file , and connect in application.proerties....so that after every app start we don't have to loginagain and validate token .
resolve the env auto reading errors, now check with postman user can login evenn after restart.

Now fronetend, we choose to first create simple login and register pages. with different routes.
then we run this ng new . --routing --style=scss --skip-tests inside frontend directory, to setup routing from start, and set style scss, and also skip spec.ts file as we are gonna testin junit in backend. this not works so go back in one directory and run this ng new frontend --routing --style=scss --skip-tests.
as for ssr and ssc, said no...mostly it help in seo. so we don't need that. no choose ai one coz here i learning but can use, as it is helpful.
ng generate component pages/login --standalone, here pages will hold like full route views login, register etc.
while components lates use like smallerreusable pieces like button, card, table , row.
now add the this login page to app.route.ts, first import it then add in array with path and component.
now we got token from backend , we have to add with every request so that we need to store but storing in localstorageis a risk of xss(cross site scripting), means through vulnerable input field or third party, or by any JS runnning on that page can access localstorage.
can use httpOnly cookie , which js can't read at all but need more setp, fornow local storage is fine as angular gave xss protection and we can sanitize inputs.
ngmodel :- dierectly controls the data it become messy when forms grow, but reactive forms:- ts file controls the data , html file only displays it. it clean can scale and easy to test.
import reactiveformsmodule in login and create new form in login.ts
now after creating html form, we will create a service file(auth.ts) for to talk to backend api.
then we make httpclient to access appwide so change in app.config.ts
then test with backend add cors in backend. and it works fine.
generate pages/ departments.
build servie of department, then component of departments.
In angular newer version it's defaul to zoneless mode, meaning angular no longer automatically watches every async operation like (.subscribe) and re render, but we have to tell "hey something changed please re render" after async update.for that we use signal.
Now will work on queue, same first sate in route then generate component.
now will create register patient component. after reegister it not able to register because it need staff access for that we need interceptors.
create a auth-interceptor file,  then register in app.config ts file.
now for route page create token page. same add route, add crete token method in service. write create token logic in component
now write a service in queue token and method in queue to fetch all queue token for department for that also add the controller in backend.
create the admin component to manage create department, set avg time, link prequesites. add in routes.
now add createdepartment in department service then in admin.ts add method.
similarly done for avg tiime and alink prerequisite.

now work on style and ui. build main layout and add router outlet, so that it can be in every page except login for that we set up in app routes.
now add guard as auth guard to protect route like which required login.
ng generate guard guards/auth --functional => --functional picks Angular's newer, simpler guard style — a plain function, not a class.
now for admin build guard.
after that updte app routes.
now create a page for register so that staff can register by admin......also link register patient api in navbar.
add hospital id injwtfilter, so that i can access hospital id with usernameand password.
create a currentuser file in security, its kind of helper so that it can read from anywhere.by using this helper we don't need to write in every service.just calls CurrentUser.getHospitalId().
update patient repo and patient service.
remove uniqunessof phone from whole app to phonenumber in each app unique. with phone number and hospitalId unique together.
Now we will implement multi-threading, Staff A thread: reads token (status WAITING) Staff B thread: reads token (status WAITING)   <- A hasn't saved yet Staff A thread: check passes, sets COMPLETED, saves
Staff B thread: check passes (it still holds the old WAITING copy), sets COMPLETED, saves.
now we will implement optimist locking to resolve this error by implementing version numbering.
update a version and set 0 from null. Now add a friendly 
Cool down, then up again.
now add same race condition solve in registerpatient, to solve if at a time a duplicate registration happen.
Now start building, Async support for like slow work, something sending an alert runs on a background thread so user isn't kept waiting. Add @Async method in backendApplication. now will create a alert service in service. now, inject alert service in queue token service. now use this service in getqueuefordeartment, to use it.
now update the security config to empty user store,so that it stops making its own default user and stops showing message like generate paddword in console.
now there is a issue, everytime the alertmessage calls, it print same token again....for that we have to implement like something the alert already been sent.....for that we will use flag...so we add one column in queue token entity and set it as false. and for that we make getter and setter there.
Now start build unit tests on junit test branch.....for this build first file to unit test patient service where it fake dependecies.
Now for a token that's already completed or submitted can't be completed again and a staff member can't complete another hospital's token
now write test methof in queuetoken service to test wait time and aleerts......then merge the junit test to main. 
There is a point where in GET /api/queue-tokens/department/{id}, patient name and patient id showing.....so it's real privacy security issue, we just add in currentuser a helper to check the user is staff or someone from public. accordingly we show the result.
In queuetokencontroller we add ternary operator to check if user logged in then show if not then not show up.
There is a issue when patient called lazily, it called patient query for every token, thats called n+1 problems, means 1 query for tokens and n queries fr patient.....so for solving this we  willimplement batch size...we can also implement join fetch or entitygraph, but thatswhen we do when we need like eevery caller needs a patient, now publilc expect different repsonse and staff login dis=fferent for that we will use batch size for public api not called the patients but for staffit called in1 query whatever the limitwe fixed lets say 50.
now build github action ci pipeline so that on every push and on every pull it test.
Now startbuilding AI part, first try to build ocr pipeline, so a prescription and report read by llm and extract the text from it.
for first we create a virtual enviornment , its like a private folder for python packages.then install  the required library.
using rapidocr a ocr itself, onnx runtime to runs the model on cpu. pymupdf , pdf reading and page reading. fastapi and uvicorn is the small web server our service will use , python-multipart lets it accepts file uploads.
Currently the text and value which is together in pdf but landing differently, now as ocr box has coordinates, boxes whose vertical position are close belong to the same row, so we group them by height and sort each row left to right. and some text are left in page so we implement text layer rung to read more pricesly.......now we build extract.py and try_create.py scripts to run and check working fine or not.
now as extract python file works, we will make a service file to call by springboot backend. we build one main.py file. by using fast api.....writeget and postmethod with global exception handlling....await filereading and threading too, so that {OCR is slow, CPU-heavy work, and running it directly inside an async function would freeze the whole server, including /health, until it finished. This line(runs_in_threadpool) moves it onto a separate thread and frees the main one.}  
main:app -> in the file main.py run the object called app. 
--reload-> restarts automatically when u save code, like spring dev tools.
Now we build one file, for likekeeping http details in one file in springboot app so that other file not even know the ocr service even exist.
first we decide the shape of reply. for this we write dto and in this we use record, which is java 17 's short way of write read only data class.like one line give all the filds, costructor, getters.The names match the JSON the Python service returns, so Jackson fills it in automatically, the same way @RequestBody fills request DTOs.
Now we will tie up all together.......so gonna build repository and service, for when staff uppload a file, the app should check that patient belong to their hospital, check the file is acceptable , save the file and read it with ocr.......and if ocr fails , upload must not be lost.
now all test done for ocr...
We will implement the rag implementation, so currently the issue is, there are full extracted text from pdf but quetsion like what was hemglobin, and search in keywords will need like....3 steps(CES) :- Chunk: - Means convert text into smaller pieces, about pragraph each, Embed:- turn each chunk or pieces into numbers. now chunk with similar meaning will get similar number, Search :- Turn the question into numbers too, find the closest chunks in postgres using pgvector.
now pull the pgvector16 , so that it has pgvector and databse too.
Now we rebuild the app, then will rebuild the demo hospital and some dummy staff values.
Now...we start building rag pipeline....first convert text into chunks......then chunks intonumbers and store in postgres with pg vector, then convert the questions into numbers too and then find the closest chunks.
we install one sentence transformer models, which runs on cpu. also install psycopg2-binary by which python talks to postgres directly.
Now will create the table to store chunks and vectors. in the table, some content are like that....vector(384) is a pgvector's column type and each row holds exactly 384 numbers, matching the model.....then document_id link back to the uploaded file, so we can say this answer came from page 2 of this report.
hospital_id and patient_id copies from document so search can be filter by patient and tenant without joining. chunk_index, the order of this piece in the original text, so results can be shown in order.
we create this table manually not through hibernate, because hibernate doesn't understand vector(384). the ocr service writes to it directly with psycopg2.
The index we created after table means, "find chunks where hospital_id=1 AND patient_id=5" without an index, postgres will read every row in table to find matches.With an index, it jumps straight to the matching rows, like looking up a word in a book's index instead of reading every page.
Now will write the chunking and embedding logic.
Now create try_rag.py to test rag.
now add the embed function in spring boot, for calling embed in ocrclient.java file.
Now will build the generate file to implement last part, means generation....where question with chunks(which we get from document) will send to single prompt and will get the output.
for that we built generated.py so that , we format llm response and get answer. and also then we implement in main.py with ask api....check with try generated and aslo with questions of multiple question. then we check with uvicorn in ocs by complete checking python working fine.
then we implement in springboot, the ocrclient, service and controlller. then test with postman work fine.
now work on frontend...build a service to talk to backend.......then create patient document pages...then component and html file...we use FormsModule (not ReactiveFormsModule) — because for the question input we're using simple (ngModel) two-way binding. The question is just a single text field, no need for the full reactive form machinery. we design, html and css and now we do app routes after that we will add in nav links. The problem is: Documents needs a patientId in the URL, but from the nav bar we don't have one yet. So this link should go to a "pick a patient" step first.
Add a now document pick option in navbar.  add getallpatient in patient file which is in service.
now create patient-picker component and update it.
Now will add search by typing ...like instant as i type...It works fine for hundreds of patients. When we have thousands, that's when you'd add server-side search !
now will build the llm triage assistant, where patient describes symptom, AI suggests a severity score (1–5) and department to go to.
flow will be like that......staaff types symptom on frontend -> angular calls backend -> backend calls python service (like ocr client pattern) -> Python sends symptoms + department list to Groq LLM ->  LLM returns severity + department suggestion ->  Shows on the create-token page.
Now  will build the python service .....we add traige in main.py and then genearte.ppy triage fn, so we tell like send the symptom and departments....then we get the severity score and department.
now as we verify the python service working, now will verify  by springboot, connect....so write code in ocr client.javawith triagemethod to connect with python. now..we're calling OcrClient directly here, no service layer in between. Why? Because there's no business logic to add — we're just passing data through to the Python service and returning the result. Adding a service class just to forward the call would be unnecessary boilerplate.
now test with postman the backend and python service and it works fine.
now comes on frontend, so that Staff types symptoms, clicks "Suggest", and the form auto-fills department and severity. for that will add a triage method in service.
we could build a different service and component for that....but for now we will write in queue-token means service and create token means in component.make for that html page too.
Got the chicken and egg problem, means curently no admin and for admin role , we need admin create.
Now will create dadhboard , charts. for this we add two more fields tokenperdeparment(how many patients are waiting in each department) and severitydistribution(how many tokens at each severity level (1-5)).
 now modify the document response for both and also service accoirdingly.
now in frontend, we add response in service simliar to backend and also update component too for charts.
Now we will implement kafka, will move from async .....why moving from async ? asyc has problems:-If the app crashes while the alert is running → that alert is lost forever. Gone. No retry.
If 1000 alerts come at once → 1000 threads spawn → your server runs out of memory and crashes.
Only this one app can react to the alert. What if tomorrow we want a separate SMS service, or an email service, or a logging service to also listen?
Kafka fixes all three:
Messages are stored on disk — app crashes, restarts, picks up where it left off. Nothing lost.
Queue handles backpressure — 1000 alerts sit in the queue, consumer processes them at its own speed. No crash.
Multiple consumers can listen to the same topic — SMS service, email service, analytics, all independently.

Instead of: AlertService.sendAlert() runs on a background thread, It becomes: Producer puts a message on a Kafka topic → Consumer picks it up and sends the alert.
Producer = the person who sends a message. In our case, when a patient's wait time is too long, our app produces (sends) an alert message to Kafka.

Consumer = the person who reads the message. A separate part of our app consumes (reads) that alert message from Kafka and actually sends the SMS/notification. Kafka sits in the middle like a WhatsApp server — holds the messages until someone reads them.
now we add a file alerteven for response in dto then make two file,  alertproducer and alertconsumer. then use that alert producer in queuetokenservice.java
Now will add the observability feature(prometheus metrices and grafana dashboards), we add dependencies for it in pom.xml,  Actuator — exposes health, info, and metrics endpoints (/actuator/health, /actuator/prometheus) and Micrometer Prometheus — formats metrics in Prometheus's format so Prometheus can scrape them. now for tells spring that expose health check , app info, Prometheus metrics endpoints publicly will add this in application.proeprties. then allow actuator apiin security config file.
Prometheus — a tool that scrapes that /actuator/prometheus endpoint every 15 seconds and stores the numbers over time. Like a fitness tracker recording your heart rate every few seconds.
Grafana — connects to Prometheus and shows the data as graphs and dashboards. Like the fitness app that shows your heart rate chart over the day.
now we will add jenkinsfile, and dockerfile(Jenkins pipeline's "Build Docker Image" stage).
FROM eclipse-temurin:17-jre-alpine — Start from a tiny Linux image that has Java 17 already installed. Alpine is a super small Linux (5 MB instead of 200 MB). JRE means "just enough Java to run apps" — we don't need the full JDK since the code is already compiled.
WORKDIR /app — All commands run inside /app folder in the container.
COPY target/*.jar app.jar — Copy the compiled .jar file (from mvnw package) into the container and name it app.jar. EXPOSE 8080 — Tell Docker this container listens on port 8080. ENTRYPOINT ["java", "-jar", "app.jar"] — When the container starts, run the app. 

Now, will add Kubernetes (K8s) — a container orchestrator. In simple words: Docker runs ONE container. Kubernetes manages HUNDREDS of containers across multiple machines.
Self-healing — our app crashes? K8s restarts it automatically within seconds
Scaling — too many users? K8s spins up 5 more copies of backend
Rolling updates — deploy a new version without downtime. K8s replaces containers one by one, so users never see a break.
Now we will create, A k8s/ folder with manifest files (YAML) that tell Kubernetes: "run 2 copies of my backend, expose it on port 8080, and here are the database credentials." We'll target minikube — a mini Kubernetes that runs on your laptop for learning. Same YAML files work on a real cloud cluster (AWS EKS, Google GKE).
deployment.yaml — how many copies of the backend to run, which Docker image to use
service.yaml — expose the backend so traffic can reach it
configmap.yaml — non-secret config (database URL, Kafka address)
secret.yaml — sensitive stuff (DB password, JWT secret)
inside Kubernetes, containers find each other by service name.
now will make configmap.yaml (Stores non-secret configuration as key-value pairs. our Spring Boot app reads these as environment variables.)
Docker = builds and runs containers
Docker Compose = runs multiple containers on one machine 
Kubernetes = runs containers across many machines, handles crashes, scaling, and deployments.
will build secret.yaml file, What this does: Same idea as ConfigMap but for sensitive values. The difference — values are base64 encoded (not plain text).
cG9zdGdyZXM= is just postgres encoded in base64. It's NOT encryption — anyone can decode it. The point is Kubernetes treats Secrets differently from ConfigMaps: they're stored encrypted in etcd (K8s database), shown as *** in logs, and can have stricter access rules.  
now will build service.yaml :- What this does: our 2 backend replicas are running, but nobody can reach them from outside. A Service is like a reception desk — traffic comes in, and the Service routes it to one of the available containers.
selector: app: swasthya-backend — "Route traffic to any container with this label." That matches the label in our Deployment.
type: NodePort — Makes the app accessible from outside the cluster on port 30080. So on minikube, we had hit http://minikube-ip:30080/api/dashboard. In production, we had use LoadBalancer type instead (which creates a real public URL). 
port: 8080 — The port inside the cluster.
targetPort: 8080 — The port the container listens on.
nodePort: 30080 — The port exposed outside the cluster.
email.
now setup on aws.....login and create and ec2 instance , download pem file for security....connect in our laptop and then download java and postgres, intialize there.
Install Java 17:

sudo yum install java-17-amazon-corretto-devel -y
Install PostgreSQL:

sudo yum install postgresql16-server postgresql16 -y
Next, initialize and start PostgreSQL:

sudo postgresql-setup --initdb

Then:

sudo systemctl start postgresql
sudo systemctl enable postgresql
Now set up the database. Run:

sudo -u postgres psql

got a postgres=# prompt. Then run these one by one:

CREATE USER swasthya WITH PASSWORD 'swasthya123';
CREATE DATABASE swasthyaqueue OWNER swasthya;
\q

Now configure PostgreSQL to allow password login. Run:

sudo sed -i 's/ident/md5/g' /var/lib/pgsql/data/pg_hba.conf
sudo systemctl restart postgresql
Then let's get our code. Run:

sudo yum install git -y
git clone https://github.com/RIZWAN1428/SwasthyaQueue.git

now build the backend:-
Now build the backend:

cd SwasthyaQueue/backend
chmod +x mvnw
./mvnw clean package -DskipTests

 
Build succeeded! Now let's create a config file for the app to connect to PostgreSQL without Redis/Kafka. now we will Run:
cat > /home/ec2-user/application-ec2.properties << 'EOF'
spring.datasource.url=jdbc:postgresql://localhost:5432/swasthyaqueue
spring.datasource.username=
spring.datasource.password=
spring.jpa.hibernate.ddl-auto=update
spring.kafka.enabled=false
spring.autoconfigure.exclude=org.springframework.boot.autoconfigure.kafka.KafkaAutoConfiguration,org.springframework.boot.autoconfigure.data.redis.RedisAutoConfiguration
server.port=8080
EOF

then will run the app:-
java -jar target/backend-0.0.1-SNAPSHOT.jar --spring.config.additional-location=file:/home/ec2-user/application-ec2.properties &

This & runs it in the background. Wait about 30 seconds and tell me what you see.
as log coming on scree, we add app.log........java -jar target/backend-0.0.1-SNAPSHOT.jar --spring.config.additional-location=file:/home/ec2-user/application-ec2.properties > /home/ec2-user/app.log 2>&1 &

After allowing cors and rmoving from application proeries.....kafka and etc...we got this working:-http://65.0.99.240:8080

now will build the same like for frontend bu on s3, as it will take as a file......and will give you like a live running html. added enviornement.ts and for prod differently.
as s3 will take time, will serve directly fron ec2..using nginx.
Nginx — it's a web server. Think of it like a receptionist. When someone visits http://65.0.99.240, nginx decides what to show them. For / it serves your Angular files. For /api/ it forwards to your Spring Boot backend. That's called a reverse proxy.

After push and reflect on aws need to do below:-

cd /home/ec2-user/SwasthyaQueue
git pull
cd backend
./mvnw clean package -DskipTests
sudo systemctl restart swasthya
cd ../frontend
NODE_OPTIONS="--max-old-space-size=512" npx ng build --configuration=production
sudo rm -rf /usr/share/nginx/html/*
sudo cp -r dist/frontend/browser/* /usr/share/nginx/html/


Now we build a chatbot, with usinga langraph ...which helps in tool callling like appointment bookings and where is how many patiens are waiting. so simple in cor service we build a tools.py, for tool calling then chatbot.py where llm prompt and after getting response to use that tools...then integrate in main......then we designing frontend. then for connecting ocr service direct ot backend without backend..we make proxy.conf.json file ../api/chat goes to Python service (port 5000), everything else /api/* goes to Spring Boot (port 8080). Order matters — the more specific rule must come first.now add in angular.json ..thisfile
