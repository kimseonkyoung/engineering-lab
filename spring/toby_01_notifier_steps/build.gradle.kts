plugins {
    java
    application
}

repositories { mavenCentral() }

dependencies {
    implementation("org.springframework:spring-context:5.3.39")   // 6단계부터 사용 (JDK 8~21에서 동작)
}

sourceSets {
    main { java.setSrcDirs(listOf("src")) }   // 기존 src/step1~6 구조 그대로 사용
}

application {
    mainClass.set("step6.Step6Main")
}

tasks.withType<JavaCompile> { options.encoding = "UTF-8" }
