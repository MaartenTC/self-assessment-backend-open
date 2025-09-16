package nl.alliander.assessment.global;

import java.util.function.Function;

public record Ok<ERR, OK>(OK value) implements Result<ERR, OK> {

    @Override
    public boolean isOk() {
        return true;
    }

    @Override
    public boolean isErr() {
        return false;
    }

    @Override
    public <OK2> Result<ERR, OK2> map(Function<OK, OK2> f) {
        return new Ok<>(f.apply(value));
    }

    @Override
    public <ERR2> Result<ERR2, OK> mapError(Function<ERR, ERR2> f) {
        return new Ok<>(value);
    }

    @Override
    public <OK2> Result<ERR, OK2> flatMap(Function<OK, Result<ERR, OK2>> f) {
        return f.apply(value);
    }

    @Override
    public OK recover(Function<ERR, OK> f) {
        return value;
    }

}