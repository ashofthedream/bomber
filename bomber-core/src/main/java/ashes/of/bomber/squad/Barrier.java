package ashes.of.bomber.squad;

import ashes.of.bomber.core.Test;

public interface Barrier {

    void init(int members);

    void enter(Test test);
    void leave(Test test);
}
