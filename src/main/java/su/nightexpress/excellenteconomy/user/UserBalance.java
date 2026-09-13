package su.nightexpress.excellenteconomy.user;

import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

import org.jspecify.annotations.NonNull;

import su.nightexpress.excellenteconomy.api.currency.ExcellentCurrency;

public class UserBalance {

    private final Map<String, Double> balanceMap;

    public UserBalance() {
        this(new ConcurrentHashMap<>());
    }

    public UserBalance(@NonNull Map<String, Double> balanceMap) {
        this.balanceMap = new ConcurrentHashMap<>(balanceMap);
    }

    /**
     * Returns a map of all currency balances.
     * 
     * @return An unmodifiable copy of the balance map.
     */
    @NonNull
    public Map<String, Double> getBalanceMap() {
        return Map.copyOf(this.balanceMap);
    }

    public void clear() {
        this.balanceMap.clear();
    }

    public void clear(@NonNull ExcellentCurrency currency) {
        this.clear(currency.getId());
    }

    public void clear(@NonNull String currencyId) {
        this.balanceMap.remove(currencyId);
    }

    public boolean has(@NonNull ExcellentCurrency currency, double amount) {
        return this.get(currency) >= amount;
    }

    public double get(@NonNull ExcellentCurrency currency) {
        return this.get(currency.getId());
    }

    public double get(@NonNull String currencyId) {
        return Math.max(0, this.balanceMap.getOrDefault(currencyId, 0D));
    }

    public void add(@NonNull ExcellentCurrency currency, double amount) {
        this.add(currency.getId(), amount);
    }

    public void add(@NonNull String currencyId, double amount) {
        this.balanceMap.compute(currencyId, (k, v) -> Math.max(0, (v == null ? 0D : v) + Math.abs(amount)));
    }

    public void remove(@NonNull ExcellentCurrency currency, double amount) {
        this.remove(currency.getId(), amount);
    }

    public void remove(@NonNull String currencyId, double amount) {
        this.balanceMap.compute(currencyId, (k, v) -> Math.max(0, (v == null ? 0D : v) - Math.abs(amount)));
    }

    /**
     * Removes the amount from the currency balance, but only if the balance covers it.
     *
     * @param currency Currency to take from.
     * @param amount   Amount to take.
     * @return Whether the balance covered the amount and was reduced by it.
     */
    public boolean removeIfEnough(@NonNull ExcellentCurrency currency, double amount) {
        return this.removeIfEnough(currency.getId(), amount);
    }

    /**
     * Removes the amount from the currency balance, but only if the balance covers it. The
     * comparison and the removal are a single atomic operation, so a concurrent change to the
     * same currency cannot slip between them.
     *
     * @param currencyId Id of the currency to take from.
     * @param amount     Amount to take.
     * @return Whether the balance covered the amount and was reduced by it.
     */
    public boolean removeIfEnough(@NonNull String currencyId, double amount) {
        double required = Math.abs(amount);
        boolean[] removed = new boolean[1];

        this.balanceMap.compute(currencyId, (k, v) -> {
            double balance = Math.max(0, v == null ? 0D : v);
            if (balance < required) return v;

            removed[0] = true;
            return balance - required;
        });

        return removed[0];
    }

    public void set(@NonNull ExcellentCurrency currency, double amount) {
        this.set(currency.getId(), currency.floorAndLimit(amount));
    }

    public void set(@NonNull String currencyId, double amount) {
        this.balanceMap.put(currencyId, Math.max(0, amount));
    }
}
