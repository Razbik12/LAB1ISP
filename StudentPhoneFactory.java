package phone;

import java.math.BigDecimal;

public class StudentPhoneFactory extends PhoneFactory {

    private static final BigDecimal DEFAULT_START_BALANCE = new BigDecimal("10.00");
    private static final double DEFAULT_INCOMING_CALL_PROBABILITY = 1.0;

    private final BigDecimal startBalance;
    private final double incomingCallProbability;

    public StudentPhoneFactory() {
        this(DEFAULT_START_BALANCE, DEFAULT_INCOMING_CALL_PROBABILITY);
    }

    public StudentPhoneFactory(BigDecimal startBalance, double incomingCallProbability) {
        this.startBalance = startBalance;
        this.incomingCallProbability = incomingCallProbability;
    }

    @Override
    protected Phone createConfiguredPhone(String phoneNumber) {
        return new PhoneBuilder()
                .withPhoneNumber(phoneNumber)
                .withBalance(startBalance)
                .withIncomingCallProbability(incomingCallProbability)
                .build();
    }
}
