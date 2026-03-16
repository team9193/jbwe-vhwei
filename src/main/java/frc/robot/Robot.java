// Copyright (c) FIRST and other WPILib contributors.
// Open Source Software; you can modify and/or share it under the terms of
// the WPILib BSD license file in the root directory of this project.

package frc.robot;

import com.revrobotics.spark.SparkMax;
import com.revrobotics.spark.config.SparkMaxConfig;
import com.revrobotics.spark.SparkBase.PersistMode;
import com.revrobotics.spark.SparkBase.ResetMode;
import com.revrobotics.spark.SparkLowLevel.MotorType;

import edu.wpi.first.util.sendable.SendableRegistry;
import edu.wpi.first.wpilibj.TimedRobot;
import edu.wpi.first.wpilibj.Timer;
import edu.wpi.first.wpilibj.XboxController;
import edu.wpi.first.wpilibj.drive.DifferentialDrive;
import edu.wpi.first.wpilibj2.command.Command;
import edu.wpi.first.wpilibj2.command.button.CommandXboxController;
import edu.wpi.first.wpilibj2.command.button.Trigger;
//import frc.robot.dispenser;

/**
 * The methods in this class are called automatically corresponding to each mode, as described in
 * the TimedRobot documentation. If you change the name of this class or the package after creating
 * this project, you must also update the Main.java file in the project.
 */
public class Robot extends TimedRobot {
/*
   * Suggestion from Team 1073:
   * Take a look at the WPILib docs, particularly the section about Subsystems and Commands. It is an extremely useful 
   * resource in establishing your codebase when you're new. 
   * The link should be something like docs.wpilib.org, though I may be wrong. Google "wpilib docs" if that doesn't work.
   * Good luck! :) 
   */
  // private Command m_autonomousCommand;
  // private LeaveAuto leaveAuto;

  private final SparkMax m_rightMotor = new SparkMax(2, MotorType.kBrushed);
  private final SparkMax m_rightMotor_follower = new SparkMax(3, MotorType.kBrushed);
  private final SparkMax m_leftMotor = new SparkMax(4, MotorType.kBrushed);
  private final SparkMax m_leftMotor_follower = new SparkMax(5, MotorType.kBrushed);

  private final SparkMax m_dispenserMotor = new SparkMax(9, MotorType.kBrushed);
 // private final SparkMax m_elevatorMotorRight_disabled = new SparkMax(10, MotorType.kBrushed);

  double speedMultiplier = 1.0;
  double steeringMultiplier = 0.8;
  double dispenserSpeed = 1.0;

  //private final CANSparkJNI m_leftMotor = new CANSparkMax(2, MotorType.kBrushed);
  private final DifferentialDrive m_robotDrive = new DifferentialDrive(m_leftMotor::set, m_rightMotor::set);
  private final XboxController m_stick = new XboxController(0);
  //CommandXboxController dispenserController = new CommandXboxController(1);
  //Trigger xButton = dispenserController.x();

  private final Timer m_timer = new Timer();

  public Robot() {
    SendableRegistry.addChild(m_robotDrive, m_leftMotor);
    SendableRegistry.addChild(m_robotDrive, m_rightMotor);
  }

  @Override
  public void robotInit() {
    // We need to invert one side of the drivetrain so that positive voltages
    // result in both sides moving forward. Depending on how your robot's
    // gearbox is constructed, you might have to invert the left side instead.

   /* CommandXboxController dispenserController = new CommandXboxController(0);
    Trigger X_Button_Trigger = dispenserController.x();
    X_Button_Trigger.onTrue(dispenser.dispenseBarnacle()); // refuses to work, ignore for now
    */
    SparkMaxConfig lm_leaderConfig = new SparkMaxConfig();
    lm_leaderConfig.inverted(true);
    

    SparkMaxConfig rm_followerConfig = new SparkMaxConfig();
    rm_followerConfig.follow(2); 

    SparkMaxConfig lm_followerConfig = new SparkMaxConfig();
    lm_followerConfig.inverted(true);
    lm_followerConfig.follow(4);

    //m_rightMotor.configure(rm_leaderConfig, ResetMode.kResetSafeParameters, PersistMode.kPersistParameters);

    m_leftMotor.configure(lm_leaderConfig, ResetMode.kResetSafeParameters, PersistMode.kPersistParameters);


    m_rightMotor_follower.configure(rm_followerConfig, ResetMode.kResetSafeParameters, PersistMode.kPersistParameters);

    m_leftMotor_follower.configure(lm_followerConfig, ResetMode.kResetSafeParameters, PersistMode.kPersistParameters);

    // some docs below for sparkmax --vv
    //https://docs.revrobotics.com/revlib/spark/configuring-a-spark

  }

  /**
   * This function is called every 20 ms, no matter the mode. Use this for items like diagnostics
   * that you want ran during disabled, autonomous, teleoperated and test.
   *
   * <p>This runs after the mode specific periodic functions, but before LiveWindow and
   * SmartDashboard integrated updating.
   */
  @Override
  public void robotPeriodic() {}

  /**
   * This autonomous (along with the chooser code above) shows how to select between different
   * autonomous modes using the dashboard. The sendable chooser code works with the Java
   * SmartDashboard. If you prefer the LabVIEW Dashboard, remove all of the chooser code and
   * uncomment the getString line to get the auto name from the text box below the Gyro
   *
   */
  @Override
  public void autonomousInit() {
    m_timer.restart();
    m_robotDrive.arcadeDrive(0,0);
    // m_autonomousCommand = leaveAuto.getAutonomousCommand();
    // if (m_autonomousCommand != null)
    // {
    //   m_autonomousCommand.schedule();
    // }
  }

  /** This function is called periodically during autonomous. */
  @Override
  public void autonomousPeriodic() {
    if (m_timer.get()< 2) {
      m_robotDrive.arcadeDrive(0, -0.5);
    }
    else {
      m_robotDrive.arcadeDrive(0, 0);
    }
  }

  /** This function is called once when teleop is enabled. */
  @Override
  public void teleopInit() {
    // if (m_autonomousCommand != null)
    // {
    //   m_autonomousCommand.cancel();
    // }
  }

/** This function is called periodically during operator control. */
public double steeringDeadzone(double controllerRightX) {
  if (Math.abs(controllerRightX) < 0.8) {
    return 0;
  }

  return controllerRightX;
}

  /** This function is called periodically during operator control. */
  @Override
  public void teleopPeriodic() {
    m_robotDrive.arcadeDrive(steeringDeadzone(m_stick.getRightX()) * steeringMultiplier, m_stick.getLeftY() * speedMultiplier);

    //If X is pressed, it should release it.

    if (m_stick.getXButton())
    {

      m_dispenserMotor.set(1.0 * dispenserSpeed);
    }
    else if (m_stick.getBButton())
    {
      m_dispenserMotor.set(-1.0 * dispenserSpeed);
    }
    else 
    {
        m_dispenserMotor.set(0);
    } 
    
  }

  /** This function is called once when the robot is disabled. */
  @Override
  public void disabledInit() {}

  /** This function is called periodically when disabled. */
  @Override
  public void disabledPeriodic() {}

  /** This function is called once when test mode is enabled. */
  @Override
  public void testInit() {}

  /** This function is called periodically during test mode. */
  @Override
  public void testPeriodic() {}

  /** This function is called once when the robot is first started up. */
  @Override
  public void simulationInit() {}

  /** This function is called periodically whilst in simulation. */
  @Override
  public void simulationPeriodic() {}
}
