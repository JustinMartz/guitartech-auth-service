package tech.guitar.auth.exception;

public class GuitarTechError {
    private String error;

    public GuitarTechError(String error) {
        this.error = error;
    }

    public String getError() {
        return error;
    }

    public void setError(String error) {
        this.error = error;
    }

}
