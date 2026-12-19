package com.nikitazernyshkin.kernix;

import java.util.List;

interface IKernixService {
    List<String> getRunningProcessNames() = 1;
    
    void forceStopPackage(String packageName) = 2;
    
    void destroy() = 16777114; 
}
