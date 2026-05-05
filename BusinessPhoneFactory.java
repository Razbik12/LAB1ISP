package phone;

import java.math.BigDecimal;

public class BusinessPhoneFactory extends PhoneFactory {

    private static final BigDecimal DEFAULT_START_BALANCE = new BigDecimal("100.00");
    private static final double DEFAULT_INCOMING_CALL_PROBABILITY = 1.0;

    private final BigDecimal startBalance;
    private final double incomingCallProbability;

    public BusinessPhoneFactory() {
        this(DEFAULT_START_BALANCE, DEFAULT_INCOMING_CALL_PROBABILITY);
    }

    public BusinessPhoneFactory(BigDecimal startBalance, double incomingCallProbability) {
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
