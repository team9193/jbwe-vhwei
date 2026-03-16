package frc.robot;

import edu.wpi.first.wpilibj2.command.Command;
import edu.wpi.first.wpilibj2.command.SequentialCommandGroup;

public class LeaveAuto extends Command
{
    public Command getAutonomousCommand()
    {
        return new SequentialCommandGroup();
    }
}
