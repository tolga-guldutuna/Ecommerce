package com.ecommerce.pim.common.results;

/**
 * Created on October 2022
 *
 * @author tolga
 */

public class ErrorDataResult<T> extends DataResult<T> {

    public ErrorDataResult(T message) {
        super(false,"205", message);
    }

}
