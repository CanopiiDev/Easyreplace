package nl.fenix.uselessxray;

/** HIGHLIGHT: wereld blijft normaal, gekozen blokken krijgen een kleur door muren heen. XRAY: de rest wordt onzichtbaar. */
public enum Mode
{
    HIGHLIGHT,
    XRAY;

    public Mode next()
    {
        return this == HIGHLIGHT ? XRAY : HIGHLIGHT;
    }
}
