//
// Created by maks on 19.06.2023.
//

#define _GNU_SOURCE // we are GNU GPLv3

#include <linux/limits.h>
#include <unistd.h>
#include <stdio.h>
#include <fcntl.h>
#include <stdlib.h>
#include <sched.h>
#include <string.h>
#include <errno.h>

#define FREQ_MAX 256
void bigcore_format_cpu_path(char* buffer, unsigned int cpu_core) {
    snprintf(buffer, PATH_MAX, "/sys/devices/system/cpu/cpu%i/cpufreq/cpuinfo_max_freq", cpu_core);
}

void bigcore_set_affinity() {
    /* GSG: tek çekirdeğe değil, en yüksek frekansın %75'inden hızlı tüm "büyük" çekirdeklere sabitler. */
    char path_buffer[PATH_MAX];
    char freq_buffer[FREQ_MAX];
    char* discard;
    unsigned long freqs[CPU_SETSIZE];
    unsigned long max_freq = 0;
    unsigned int corecnt = 0;
    while(corecnt < CPU_SETSIZE) {
        bigcore_format_cpu_path(path_buffer, corecnt);
        int corefreqfd = open(path_buffer, O_RDONLY);
        if(corefreqfd == -1) break;
        ssize_t read_count = read(corefreqfd, freq_buffer, FREQ_MAX - 1);
        close(corefreqfd);
        if(read_count < 0) read_count = 0;
        freq_buffer[read_count] = 0;
        freqs[corecnt] = strtoul(freq_buffer, &discard, 10);
        if(freqs[corecnt] > max_freq) max_freq = freqs[corecnt];
        corecnt++;
    }
    if(corecnt == 0 || max_freq == 0) {
        printf("bigcore: could not read CPU frequencies, skipping\n");
        return;
    }
    cpu_set_t bigcore_affinity_set;
    CPU_ZERO(&bigcore_affinity_set);
    unsigned int picked = 0;
    for(unsigned int i = 0; i < corecnt; i++) {
        if(freqs[i] * 4 >= max_freq * 3) {
            CPU_SET(i, &bigcore_affinity_set);
            picked++;
        }
    }
    printf("bigcore: %u of %u cores selected (max %lu kHz)\n", picked, corecnt, max_freq);
    int result = sched_setaffinity(0, sizeof(cpu_set_t), &bigcore_affinity_set);
    if(result != 0) {
        printf("bigcore: setting affinity failed: %s\n", strerror(errno));
    }else{
        printf("bigcore: forced current thread onto big cores\n");
    }
}
