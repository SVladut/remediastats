package com.example.remediaStats.modules.taskuri.dto.response;

/**
 * DTO de sumar pentru task-uri.
 */
public class TaskSummaryResponse {

    private long total;
    private long deschise;
    private long inLucru;
    private long finalizate;
    private long blocate;
    private long anulate;
    private long intarziate;

    public long getTotal() {
        return total;
    }

    public void setTotal(long total) {
        this.total = total;
    }

    public long getDeschise() {
        return deschise;
    }

    public void setDeschise(long deschise) {
        this.deschise = deschise;
    }

    public long getInLucru() {
        return inLucru;
    }

    public void setInLucru(long inLucru) {
        this.inLucru = inLucru;
    }

    public long getFinalizate() {
        return finalizate;
    }

    public void setFinalizate(long finalizate) {
        this.finalizate = finalizate;
    }

    public long getBlocate() {
        return blocate;
    }

    public void setBlocate(long blocate) {
        this.blocate = blocate;
    }

    public long getAnulate() {
        return anulate;
    }

    public void setAnulate(long anulate) {
        this.anulate = anulate;
    }

    public long getIntarziate() {
        return intarziate;
    }

    public void setIntarziate(long intarziate) {
        this.intarziate = intarziate;
    }
}
