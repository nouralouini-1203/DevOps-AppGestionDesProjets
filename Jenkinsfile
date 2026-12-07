pipeline {
    agent any

    options {
        skipDefaultCheckout()
        disableConcurrentBuilds()
    }

    parameters {
        string(name: 'REVISION', defaultValue: 'refs/heads/main', description: 'Commit ou branche Git à construire')
    }

    environment {
        SPRING_DATASOURCE_URL = 'jdbc:mysql://127.0.0.1:13306/test_db'
        SPRING_JPA_HIBERNATE_DDL_AUTO = 'create-drop'
        SPRING_JPA_DATABASE_PLATFORM = 'org.hibernate.dialect.MariaDBDialect'
        SPRING_JPA_PROPERTIES_HIBERNATE_BOOT_ALLOW_JDBC_METADATA_ACCESS = 'false'
    }

    stages {
        stage('GIT') {
            steps {
                script {
                    def source = checkout scmGit(
                        branches: [[name: params.REVISION]],
                        userRemoteConfigs: [[url: 'https://github.com/nouralouini-1203/DevOps-AppGestionDesProjets.git']]
                    )
                    env.GIT_COMMIT = source.GIT_COMMIT
                }
            }
        }
        stage('Build') {
            steps {
                dir('backend') {
                    script { maven('clean compile') }
                }
            }
        }
        stage('Tests') {
            steps {
                dir('backend') {
                    withCredentials([usernamePassword(credentialsId: 'tp-db', usernameVariable: 'SPRING_DATASOURCE_USERNAME', passwordVariable: 'SPRING_DATASOURCE_PASSWORD')]) {
                        script {
                            maven('org.jacoco:jacoco-maven-plugin:0.8.13:prepare-agent test org.jacoco:jacoco-maven-plugin:0.8.13:report')
                        }
                    }
                }
            }
            post {
                always { junit testResults: 'backend/target/surefire-reports/TEST-*.xml', allowEmptyResults: true }
            }
        }
        stage('SonarQube') {
            steps {
                writeFile file: 'sonar-maven-settings.xml', text: '''<settings>
                    <pluginGroups>
                        <pluginGroup>org.sonarsource.scanner.maven</pluginGroup>
                    </pluginGroups>
                </settings>'''
                dir('backend') {
                    withSonarQubeEnv('SonarQube-TP') {
                        withEnv(['MAVEN_ARGS=-s ../sonar-maven-settings.xml']) {
                            script {
                                maven('sonar:sonar -Dsonar.projectKey=esprit-tp5 ' +
                                      '-Dsonar.scm.revision=' + env.GIT_COMMIT)
                            }
                        }
                    }
                }
            }
        }
        stage('Quality Gate') {
            steps {
                timeout(time: 10, unit: 'MINUTES') {
                    script {
                        def gate = waitForQualityGate()
                        if (gate.status != 'OK') {
                            error("Quality Gate SonarQube : ${gate.status}")
                        }
                    }
                }
            }
        }
        stage('Package') {
            steps {
                dir('backend') {
                    script { maven('package -DskipTests') }
                }
                archiveArtifacts artifacts: 'backend/target/*.jar', fingerprint: true
            }
        }
    }
}

def maven(String goals) {
    if (isUnix()) {
        sh "mvn -B -ntp ${goals}"
    } else {
        bat "mvn -B -ntp ${goals}"
    }
}
