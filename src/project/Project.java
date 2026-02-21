
package project;

import javafx.application.Application;
import javafx.stage.Stage;
import javafx.scene.*;
import javafx.scene.control.Label;
import javafx.scene.layout.StackPane;
import javafx.geometry.Pos;
import javafx.scene.input.*;
import javafx.scene.paint.*;
import javafx.scene.shape.*;
import javafx.scene.transform.*;
import javafx.scene.image.*;
import javafx.animation.*;
import static javafx.application.Application.launch;

public class Project extends Application {
  private static final int WIDTH = 1200;
  private static final int HEIGHT = 800;

  private double mouseX, mouseY;
  private double angleX = 0;
  private double angleY = 0;

  @Override

  public void start(Stage primaryStage) {

    // 1. Create Planets
    PhongMaterial earthMaterial = new PhongMaterial();
    earthMaterial.setDiffuseMap(new Image(getClass().getResourceAsStream("/project/earthTextureMap.jpg")));
    earthMaterial.setSpecularMap(new Image(getClass().getResourceAsStream("/project/earthSpecularMap.jpg")));
    earthMaterial.setBumpMap(new Image(getClass().getResourceAsStream("/project/earthBumpMap.jpg")));
    earthMaterial.setSelfIlluminationMap(new Image(getClass().getResourceAsStream("/project/earthLightMap.jpg")));

    Sphere earth = new Sphere(25);
    earth.setMaterial(earthMaterial);
    earth.setRotationAxis(Rotate.Y_AXIS);

    PhongMaterial marsMaterial = new PhongMaterial();
    marsMaterial.setDiffuseMap(new Image(getClass().getResourceAsStream("/project/mars.jpg")));
    Sphere mars = new Sphere(18);
    mars.setMaterial(marsMaterial);
    mars.setTranslateX(60);
    mars.setRotationAxis(Rotate.Y_AXIS);

    PhongMaterial mercuryMaterial = new PhongMaterial();
    mercuryMaterial.setDiffuseMap(new Image(getClass().getResourceAsStream("/project/mercury.jpg")));
    Sphere mercury = new Sphere(18);
    mercury.setMaterial(mercuryMaterial);
    mercury.setTranslateX(-60);
    mercury.setRotationAxis(Rotate.Y_AXIS);

    Group world = new Group();
    world.getChildren().addAll(earth, mars, mercury);

    // 2. Create Skybox (Fixes background issue)
    Sphere skybox = new Sphere(1000);
    skybox.setCullFace(CullFace.NONE); // Visible from inside
    PhongMaterial skyMat = new PhongMaterial();
    skyMat.setDiffuseMap(new Image(getClass().getResourceAsStream("/project/galaxy.jpg")));
    skybox.setMaterial(skyMat);

    // 3. Lighting
    AmbientLight ambientLight = new AmbientLight(Color.DIMGRAY);
    PointLight sunLight = new PointLight(Color.WHITE);
    sunLight.setTranslateZ(-100);

    // 4. Camera Setup
    Camera camera = new PerspectiveCamera(true);
    camera.setNearClip(1);
    camera.setFarClip(2000);
    camera.setTranslateZ(-200);

    // Camera Hierarchy for 3D Orbit (Gimbal Structure)
    // xTiltGroup handles vertical tilt (up/down)
    Group xTiltGroup = new Group(camera);
    Rotate xRotate = new Rotate(0, 0, 0, 0, Rotate.X_AXIS);
    xTiltGroup.getTransforms().add(xRotate);

    // yOrbitGroup handles horizontal rotation (360 orbit)
    Group yOrbitGroup = new Group(xTiltGroup);
    Rotate yRotate = new Rotate(0, 0, 0, 0, Rotate.Y_AXIS);
    yOrbitGroup.getTransforms().add(yRotate);

    // 5. 3D SubScene
    Group root3D = new Group(skybox, world, ambientLight, sunLight, yOrbitGroup);
    SubScene subScene = new SubScene(root3D, WIDTH, HEIGHT, true, SceneAntialiasing.BALANCED);
    subScene.setCamera(camera);

    // 6. UI Indicator (Advanced Controller)
    javafx.scene.layout.VBox uiContainer = new javafx.scene.layout.VBox(10);
    uiContainer.setStyle(
        "-fx-background-color: rgba(10, 10, 20, 0.85); -fx-padding: 15px; -fx-background-radius: 15px; -fx-border-color: rgba(255,255,255,0.1); -fx-border-radius: 15px; -fx-effect: dropshadow(three-pass-box, rgba(0,0,0,0.5), 10, 0, 0, 5);");
    uiContainer.setMaxSize(javafx.scene.layout.Region.USE_PREF_SIZE, javafx.scene.layout.Region.USE_PREF_SIZE);

    // Header
    Label header = new Label("CONTROLS");
    header.setStyle("-fx-font-size: 12px; -fx-font-weight: bold; -fx-text-fill: #888888; -fx-padding: 0 0 5 0;");

    // Mouse Row
    javafx.scene.layout.HBox mouseRow = new javafx.scene.layout.HBox(10);
    Label mouseIcon = new Label("🖱️");
    mouseIcon.setStyle("-fx-font-size: 20px;");
    Label mouseText = new Label("Rotate / Zoom");
    mouseText.setStyle("-fx-text-fill: white; -fx-font-size: 12px;");
    mouseRow.getChildren().addAll(mouseIcon, mouseText);
    mouseRow.setAlignment(Pos.CENTER_LEFT);

    // Space Row
    javafx.scene.layout.HBox spaceRow = new javafx.scene.layout.HBox(10);
    Label spaceIcon = new Label("␣"); // Space symbol
    spaceIcon.setStyle(
        "-fx-font-size: 16px; -fx-font-weight: bold; -fx-border-color: white; -fx-border-radius: 4px; -fx-padding: 0 5 0 5; -fx-text-fill: white;");
    Label spaceText = new Label("Cinematic Mode");
    spaceText.setStyle("-fx-text-fill: white; -fx-font-size: 12px;");
    spaceRow.getChildren().addAll(spaceIcon, spaceText);
    spaceRow.setAlignment(Pos.CENTER_LEFT);

    uiContainer.getChildren().addAll(header, mouseRow, spaceRow);
    StackPane.setAlignment(uiContainer, Pos.TOP_LEFT);
    StackPane.setMargin(uiContainer, new javafx.geometry.Insets(20));

    // 7. Main Layout
    StackPane mainRoot = new StackPane(subScene, uiContainer);
    Scene scene = new Scene(mainRoot);

    // Interaction Logic
    addScrollZoom(scene, camera); // Zoom moves camera now
    addMouseRotation(scene, world);

    // Variables for Animation
    final boolean[] isAutomatic = { false };

    // Toggle Key
    scene.setOnKeyPressed(event -> {
      if (event.getCode() == KeyCode.SPACE) {
        isAutomatic[0] = !isAutomatic[0];
        if (isAutomatic[0]) {
          // Cinematic Active
          mouseRow.setOpacity(0.3); // Dim mouse controls
          spaceRow.setOpacity(1.0);
          spaceText.setText("Stop Cinematic");
          spaceText.setStyle("-fx-text-fill: #00ffff; -fx-font-weight: bold;");
          spaceIcon.setStyle(
              "-fx-font-size: 16px; -fx-font-weight: bold; -fx-border-color: #00ffff; -fx-border-radius: 4px; -fx-padding: 0 5 0 5; -fx-text-fill: #00ffff;");
        } else {
          // Manual Active
          mouseRow.setOpacity(1.0); // Highlight mouse controls
          spaceRow.setOpacity(0.7);
          spaceText.setText("Start Cinematic");
          spaceText.setStyle("-fx-text-fill: white;");
          spaceIcon.setStyle(
              "-fx-font-size: 16px; -fx-font-weight: bold; -fx-border-color: white; -fx-border-radius: 4px; -fx-padding: 0 5 0 5; -fx-text-fill: white;");
        }
      }
    });

    AnimationTimer timer = new AnimationTimer() {
      double time = 0;

      @Override
      public void handle(long now) {
        // Planet Rotation
        earth.setRotate(earth.getRotate() - 0.2);
        mars.setRotate(mars.getRotate() - 0.15);
        mercury.setRotate(mercury.getRotate() - 0.3);

        if (isAutomatic[0]) {
          // Cinematic Mode: Helical Orbit (Horizontal Spin + Vertical Tilt Wave)
          time += 0.01;

          // 360 Horizontal Orbit (Pivoted at 0,0,0)
          yRotate.setAngle(yRotate.getAngle() + 0.2);

          // Vertical Tilt (Sine Wave, Pivoted at 0,0,0)
          xRotate.setAngle(Math.sin(time) * 20);

        } else {
          // Manual Mode: Smooth Reset to Original Preview
          yRotate.setAngle(lerp(yRotate.getAngle(), 0, 0.05));
          xRotate.setAngle(lerp(xRotate.getAngle(), 0, 0.05));
        }
      }

      // Linear Interpolation Helper
      private double lerp(double start, double end, double amount) {
        return start + amount * (end - start);
      }
    };
    timer.start();

    primaryStage.setTitle("Solar System 3D");
    primaryStage.setScene(scene);
    primaryStage.show();

  }

  // Bonus Task: Cubic Bezier Math Helper
  private double cubicBezier(double p0, double p1, double p2, double p3, double t) {
    return Math.pow(1 - t, 3) * p0 +
        3 * Math.pow(1 - t, 2) * t * p1 +
        3 * (1 - t) * Math.pow(t, 2) * p2 +
        Math.pow(t, 3) * p3;
  }

  private void addScrollZoom(Scene scene, Node node) {
    scene.setOnScroll((ScrollEvent event) -> {
      double delta = event.getDeltaY() * 0.1;
      node.setTranslateZ(node.getTranslateZ() + delta);
    });
  }

  private void addMouseRotation(Scene scene, Node node) {
    scene.setOnMousePressed(event -> {
      mouseX = event.getSceneX();
      mouseY = event.getSceneY();
    });
    scene.setOnMouseDragged(event -> {
      angleX += (event.getSceneY() - mouseY);
      angleY += (event.getSceneX() - mouseX);
      node.getTransforms().setAll(
          new Rotate(angleX, Rotate.X_AXIS),
          new Rotate(angleY, Rotate.Y_AXIS));
      mouseX = event.getSceneX();
      mouseY = event.getSceneY();
    });
  }

  public static void main(String[] args) {
    System.out.println("Instructions: "
        + "\n"
        + "- Click/drag mouse to rotate scene."
        + "\n"
        + "- Scroll to zoom in/out."
        + "\n"
        + "\n- Click on shape to apply individual transformations"
        + "\n- Click on empty space to apply scene transformations"
        + "\n\nKeyboard-controlled Transformations:"
        + "\n- Translate:      Arrows"
        + "\n- Zoom In/Out:    +/- keys"
        + "\n- Scale Up/Down:  1/2 keys"
        + "\n- Rotate along x-axis:  X/Z keys"
        + "\n- Rotate along y-axis:  Y/U keys\n");
    launch(args);

  }
}
