package nl.alliander.assessment.global;


import java.util.function.Function;

public record Err<ERR, OK>(ERR error) implements Result<ERR, OK> {

    @Override
    public boolean isOk() {
        return false;
    }

    @Override
    public boolean isErr() {
        return true;
    }

    @Override
    public <OK2> Result<ERR, OK2> map(Function<OK, OK2> f) {
        return new Err<>(error);
    }

    @Override
    public <ERR2> Result<ERR2, OK> mapError(Function<ERR, ERR2> f) {
        return new Err<>(f.apply(error));
    }


    @Override
    public <OK2> Result<ERR, OK2> flatMap(Function<OK, Result<ERR, OK2>> f) {
        return new Err<>(error);
    }

    @Override
    public OK recover(Function<ERR, OK> f) {
        return f.apply(error);
    }
}
