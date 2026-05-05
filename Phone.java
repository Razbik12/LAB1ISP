package phone;

import java.math.BigDecimal;
import java.math.RoundingMode;

public class Phone {

    private static final BigDecimal CALL_PRICE = new BigDecimal("15.00");
    private static final int MONEY_SCALE = 2;
    private static final double MIN_INCOMING_CALL_PROBABILITY = 0.0;
    private static final double MAX_INCOMING_CALL_PROBABILITY = 1.0;

    private final String phoneNumber;

    private BigDecimal balance;
    private double incomingCallProbability;
    private PhoneState state;

    Phone(String phoneNumber,
          BigDecimal balance,
          double incomingCallProbability,
          PhoneState state) {
        this.phoneNumber = phoneNumber;
        this.balance = balance;
        this.incomingCallProbability = incomingCallProbability;
        this.state = state;
    }

    public String getPhoneNumber() {
        return phoneNumber;
    }

    public BigDecimal getBalance() {
        return balance;
    }

    public String getFormattedBalance() {
        return balance.setScale(MONEY_SCALE, RoundingMode.HALF_UP).toPlainString();
    }

    public double getIncomingCallProbability() {
        return incomingCallProbability;
    }

    public PhoneStateName getStateName() {
        return state.getStateName();
    }

    public String getFormattedStateName() {
        return state.getStateName().getDisplayName();
    }

    public void call(String targetPhoneNumber) {
        state.call(this, targetPhoneNumber);
    }

    public void receiveIncomingCall() {
        state.receiveIncomingCall(this);
    }

    public void answer() {
        state.answer(this);
    }

    public void endCall() {
        state.endCall(this);
    }

    public void topUpBalance(BigDecimal amount) {
        state.topUpBalance(this, amount);
    }

    public void changeIncomingCallProbability(double incomingCallProbability) {
        validateIncomingCallProbability(incomingCallProbability);
        this.incomingCallProbability = incomingCallProbability;
        System.out.println("Вероятность входящего звонка изменена на " + incomingCallProbability);
    }

    public boolean isBlocked() {
        return state.getStateName() == PhoneStateName.BLOCKED;
    }

    public boolean hasNegativeBalance() {
        return balance.signum() < 0;
    }

    void writeOffCallPrice() {
        balance = balance.subtract(CALL_PRICE);
    }

    void addBalance(BigDecimal amount) {
        balance = balance.add(amount);
    }

    void changeState(PhoneState newState) {
        PhoneStateName oldStateName = state.getStateName();
        state = newState;
        PhoneStateName newStateName = state.getStateName();
        System.out.println("Состояние изменено: "
                + oldStateName.getDisplayName()
                + " -> "
                + newStateName.getDisplayName());
    }

    private void validateIncomingCallProbability(double incomingCallProbability) {
        if (incomingCallProbability < MIN_INCOMING_CALL_PROBABILITY
                || incomingCallProbability > MAX_INCOMING_CALL_PROBABILITY) {
            throw new IllegalArgumentException("Вероятность входящего звонка должна быть в диапазоне от 0 до 1");
        }
    }
}
