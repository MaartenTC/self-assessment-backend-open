package nl.alliander.assessment.global;


import java.util.Optional;
import java.util.function.Function;
import java.util.function.Supplier;

public sealed interface Result<ERR, OK> permits Err, Ok {

    boolean isOk();

    boolean isErr();

    <OK2> Result<ERR, OK2> map(Function<OK, OK2> f);


    <ERR2> Result<ERR2, OK> mapError(Function<ERR, ERR2> f);


    <OK2> Result<ERR, OK2> flatMap(Function<OK, Result<ERR, OK2>> f);

    OK recover(Function<ERR, OK> f);

    static <OK2, ERR2> Result<ERR2, OK2> fromOptional(Optional<OK2> o, Supplier<ERR2> e) {
        return o.map(ok2 -> (Result<ERR2, OK2>) new Ok<>(ok2)).orElseGet(() -> new Err<>(e.get()));
    }
}