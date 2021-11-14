name := "doctor-patient-matchmaking"
version := "1.0-SNAPSHOT"
scalaVersion := "2.13.10"

lazy val root = (project in file("."))
  .enablePlugins(PlayScala)
  .settings(
    libraryDependencies ++= Seq(
      guice,
      "org.scalatestplus.play" %% "scalatestplus-play" % "5.1.0" % Test
    ),
    // Java 17 compatibility
    javacOptions ++= Seq("-source", "11", "-target", "11"),
    // Disable problematic features
    Assets / pipelineStages := Seq.empty
  )

ThisBuild / evictionErrorLevel := Level.Info

libraryDependencies ++= Seq(
  guice,
  "org.scalatestplus.play" %% "scalatestplus-play" % "5.1.0" % Test,
  // Add these database dependencies:
  "com.typesafe.play" %% "play-slick" % "6.1.0",
  "com.typesafe.play" %% "play-slick-evolutions" % "6.1.0",
  "org.postgresql" % "postgresql" % "42.7.1",
  "com.h2database" % "h2" % "2.2.224" % Test
)