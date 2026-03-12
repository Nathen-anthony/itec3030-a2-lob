package ca.yorku.cmg.lob.stockexchange.tradingagent;

import ca.yorku.cmg.lob.stockexchange.StockExchange;
import ca.yorku.cmg.lob.stockexchange.events.Event;
import ca.yorku.cmg.lob.stockexchange.events.NewsBoard;
import ca.yorku.cmg.lob.trader.Trader;

/**
 * A trading agent that receives news and reacts by submitting ask or bid orders.
 */
public abstract class TradingAgent implements INewsObserver {

    protected Trader t;
    protected StockExchange exc;
    protected NewsBoard news;

    /**
     * Constructor
     */
    public TradingAgent(Trader t, StockExchange e, NewsBoard n) {
        this.t = t;
        this.exc = e;
        this.news = n;

        // ✅ Register this agent as an observer
        this.news.registerObserver(this);
    }

    /**
     * Polling model support (still used by pollingTest)
     */
    public void timeAdvancedTo(long time) {
        Event e = news.getEventAt(time);
        if (e != null) {
            update(e);
        }
    }

    /**
     * Observer update method (Push model)
     */
    @Override
    public void update(Event e) {

        int positionInSecurity =
                exc.getAccounts()
                        .getTraderAccount(t)
                        .getPosition(e.getSecrity().getTicker());

        if (positionInSecurity > 0) {
            actOnEvent(
                    e,
                    positionInSecurity,
                    exc.getPrice(e.getSecrity().getTicker())
            );
        }
    }

    /**
     * Strategy hook (implemented by subclasses or via Strategy pattern)
     */
    protected abstract void actOnEvent(Event e, int pos, int price);
}