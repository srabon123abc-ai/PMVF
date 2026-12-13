package pmvf;

import javafx.fxml.FXML;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.TextArea;
import javafx.scene.control.TextField;
import java.util.ArrayList;
import java.util.List;
import java.util.Random;

// Connects main.fxml (screen) with the classes. ENCAPSULATION: all fields and helpers are private.
public class Controller {
    @FXML private TextField myName, myNid, targetNid, otpField;
    @FXML private Button verifyBtn;
    @FXML private Label smsLabel, msgLabel;
    @FXML private TextArea result;

    private Database db;
    private Citizen me, target;
    private String otp;
    private int attempts;

    @FXML
    private void initialize() {
        try {
            db = new Database();
        } catch (Exception e) {
            msgLabel.setText("Database error: " + e.getMessage());
        }
    }

    // Button 1: GATE 1 (searcher check) + send OTP to the target (simulated SMS)
    @FXML
    private void onRequest() {
        result.clear();
        msgLabel.setText("");
        smsLabel.setText("");
        reset();
        try {
            me = db.find(myNid.getText().trim());
            if (me == null || !me.getName().equalsIgnoreCase(myName.getText().trim())) {
                db.log(myName.getText(), targetNid.getText(), "REJECTED_REQUESTER");
                throw new AccessDeniedException("403 Access Denied: your name and NID do not match our registry.");
            }
            target = db.find(targetNid.getText().trim());
            if (target == null) throw new AccessDeniedException("Person not found in the registry.");
            if (target.getNid().equals(me.getNid())) throw new AccessDeniedException("You cannot verify yourself.");

            otp = String.format("%06d", new Random().nextInt(1_000_000));
            String ph = target.getPhone();
            smsLabel.setText("[Simulated SMS to " + ph.substring(0, 3) + "****" + ph.substring(ph.length() - 3)
                    + "]  OTP = " + otp);
            db.log(me.getName(), target.getName(), "CONSENT_REQUESTED");
            verifyBtn.setDisable(false);
        } catch (AccessDeniedException e) {
            msgLabel.setText(e.getMessage());
            reset();
        } catch (Exception e) {
            msgLabel.setText("Error: " + e.getMessage());
        }
    }

    // Button 2: GATE 2 (OTP consent, max 3 attempts), then show the profile
    @FXML
    private void onVerify() {
        if (otp == null) return;
        try {
            if (!otp.equals(otpField.getText().trim())) {
                if (++attempts >= 3) {
                    db.log(me.getName(), target.getName(), "CONSENT_DENIED");
                    reset();
                    smsLabel.setText("");
                    throw new AccessDeniedException("403 Access Denied: no consent from the person.");
                }
                msgLabel.setText("Wrong OTP. Attempts left: " + (3 - attempts));
                return;
            }
            msgLabel.setText("");
            show(target);
            db.log(me.getName(), target.getName(), "VERIFIED");
            reset();
            smsLabel.setText("");
            otpField.clear();
        } catch (AccessDeniedException e) {
            msgLabel.setText(e.getMessage());
        } catch (Exception e) {
            msgLabel.setText("Error: " + e.getMessage());
        }
    }

    private void reset() {
        otp = null;
        target = null;
        attempts = 0;
        verifyBtn.setDisable(true);
    }

    private void show(Citizen c) {
        List<String> findings = new ArrayList<>();
        RiskFlag flag = new RiskEngine().assess(c, findings);

        StringBuilder sb = new StringBuilder();
        sb.append("Name           : ").append(c.getName()).append('\n');
        sb.append("NID            : ").append(c.getNid()).append('\n');
        sb.append("Father         : ").append(c.getFatherName()).append('\n');
        sb.append("Date of birth  : ").append(c.getDob()).append('\n');
        sb.append("Phone          : ").append(c.getPhone()).append('\n');
        sb.append("Occupation     : ").append(c.getRole()).append('\n');
        sb.append("Address        : ").append(c.getAddress()).append('\n');
        sb.append("Marital status : ").append(c.maritalStatus()).append('\n');
        for (MarriageRecord m : c.getMarriages())
            sb.append("  - ").append(m.getSpouse()).append(" | married ").append(m.getMarriageDate())
              .append(" | ").append(m.isActive() ? "ACTIVE" : "DIVORCED " + m.getDivorceDate()).append('\n');
        sb.append("RISK FLAG      : ").append(flag).append('\n');
        for (String f : findings) sb.append("  * ").append(f).append('\n');
        result.setText(sb.toString());
    }
}
