pipeline{
    //Run this pipeline on any available Jenkins machine.
    //  If a company has 10 build servers, Jenkins picks whichever is free.
    agent any

    environment{
        JAVA_HOME = tool('JDK-21')
        DOCKER_IMAGE = 'swasthyaqueue-backend'
        DOCKER_TAG = "${BUILD_NUMBER}"
    }

     stages { 
        //stage('Checkout') — Pulls your code from GitHub. 
        //checkout scm means "pull from whatever repo this pipeline is connected to."
        stage('Checkout') {
            steps {
                checkout scm
            }
        }
        //stage('Build') — cd backend, then mvnw clean package -DskipTests.
        //  Compiles the code into a .jar file. We skip tests here because the next stage runs them separately.
        stage('Build') {
            steps {
                dir('backend') {
                    sh './mvnw clean package -DskipTests'
                }
            }
        }
        //stage('Test') — Runs mvnw test. 
        // The post { always { junit ... } } part tells Jenkins to read the test result XML files, so Jenkins UI shows a nice pass/fail report with graphs.
         stage('Test') {
            steps {
                dir('backend') {
                    sh './mvnw test'
                }
            }
            post {
                always {
                    dir('backend') {
                        junit 'target/surefire-reports/*.xml'
                    }
                }
            }
         }
//stage('Build Docker Image') — Builds a Docker image from the backend code.
//  Tags it twice — once with the build number (for rollbacks) and once as latest.
        stage('Build Docker Image') {
            steps {
                dir('backend') {
                    sh "docker build -t ${DOCKER_IMAGE}:${DOCKER_TAG} ."
                    sh "docker tag ${DOCKER_IMAGE}:${DOCKER_TAG} ${DOCKER_IMAGE}:latest"
                }
            }
        }
//stage('Deploy to Staging') — Only runs on the main branch (when { branch 'main' }).
//  Starts the infrastructure via Docker Compose, then runs the backend container.
//On a feature branch, it stops after building the Docker image.
        stage('Deploy to Staging') {
            when {
                branch 'main'
            }
            steps {
                sh 'docker compose -f docker-compose.yml up -d'
                dir('backend') {
                    sh "docker run -d --name swasthya-backend --network host ${DOCKER_IMAGE}:latest"
                }
            }
        }
   
    }
// /post { } — Runs after all stages. Prints success or failure message.
//  In a real setup, this would send a Slack notification or email.
    post {
        success {
            echo '>>> Pipeline completed successfully!'
        }
        failure {
            echo '>>> Pipeline failed. Check the logs above.'
        }
    }

}