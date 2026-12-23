# Question 1

En éxécutant `!nvidia-smi`, on obtient par exemple : 

```powershell
Tue Oct  6 15:03:37 2026       
+-----------------------------------------------------------------------------------------+
| NVIDIA-SMI 580.178.04             Driver Version: 580.178.04     CUDA Version: 13.0     |
+-----------------------------------------+------------------------+----------------------+
| GPU  Name                 Persistence-M | Bus-Id          Disp.A | Volatile Uncorr. ECC |
| Fan  Temp   Perf          Pwr:Usage/Cap |           Memory-Usage | GPU-Util  Compute M. |
|                                         |                        |               MIG M. |
|=========================================+========================+======================|
|   0  Tesla T4                       Off |   00000000:00:04.0 Off |                    0 |
| N/A   35C    P8              9W /   70W |       0MiB /  15360MiB |      0%      Default |
|                                         |                        |                  N/A |
+-----------------------------------------+------------------------+----------------------+
|   1  Tesla T4                       Off |   00000000:00:05.0 Off |                    0 |
| N/A   44C    P8             10W /   70W |       0MiB /  15360MiB |      0%      Default |
|                                         |                        |                  N/A |
+-----------------------------------------+------------------------+----------------------+

+-----------------------------------------------------------------------------------------+
| Processes:                                                                              |
|  GPU   GI   CI              PID   Type   Process name                        GPU Memory |
|        ID   ID                                                               Usage      |
|=========================================================================================|
|  No running processes found                                                             |
+-----------------------------------------------------------------------------------------+
```

La version du driver installée est `580.82.07`. Il y a un seul GPU d'indice `0`

# Question 2

En exécutant `!nvidia-smi -q`, on obtient :

```powershell
==============NVSMI LOG==============

Timestamp                                              : Tue Oct  6 15:09:18 2026
Driver Version                                         : 580.178.04
CUDA Version                                           : 13.0

Attached GPUs                                          : 2
GPU 00000000:00:04.0
    Product Name                                       : Tesla T4
    Product Brand                                      : NVIDIA
    Product Architecture                               : Turing
    Display Mode                                       : Requested functionality has been deprecated
    Display Attached                                   : Yes
    Display Active                                     : Disabled
    Persistence Mode                                   : Disabled
    Addressing Mode                                    : None
    MIG Mode
        Current                                        : N/A
        Pending                                        : N/A
    Accounting Mode                                    : Disabled
    Accounting Mode Buffer Size                        : 4000
    Driver Model
        Current                                        : N/A
        Pending                                        : N/A
    Serial Number                                      : 1561920023909
    GPU UUID                                           : GPU-ab5bdd36-a157-7f82-3a5b-675f4bf549f0
    GPU PDI                                            : 0xe7c4d708460739c9
    Minor Number                                       : 0
    VBIOS Version                                      : 90.04.A7.00.01
    MultiGPU Board                                     : No
    Board ID                                           : 0x4
    Board Part Number                                  : 900-2G183-6300-T00
    GPU Part Number                                    : 1EB8-895-A1
    FRU Part Number                                    : N/A
    Platform Info
        Chassis Serial Number                          : N/A
        Slot Number                                    : N/A
        Tray Index                                     : N/A
        Host ID                                        : N/A
        Peer Type                                      : N/A
        Module Id                                      : 1
        GPU Fabric GUID                                : N/A
    Inforom Version
        Image Version                                  : G183.0200.00.02
        OEM Object                                     : 1.1
        ECC Object                                     : 5.0
        Power Management Object                        : N/A
    Inforom BBX Object Flush
        Latest Timestamp                               : N/A
        Latest Duration                                : N/A
    GPU Operation Mode
        Current                                        : N/A
        Pending                                        : N/A
    GPU C2C Mode                                       : N/A
    GPU Virtualization Mode
        Virtualization Mode                            : Pass-Through
        Host VGPU Mode                                 : N/A
        vGPU Heterogeneous Mode                        : N/A
    GPU Recovery Action                                : None
    GSP Firmware Version                               : 580.178.04
    IBMNPU
        Relaxed Ordering Mode                          : N/A
    PCI
        Bus                                            : 0x00
        Device                                         : 0x04
        Domain                                         : 0x0000
        Base Classcode                                 : 0x3
        Sub Classcode                                  : 0x2
        Device Id                                      : 0x1EB810DE
        Bus Id                                         : 00000000:00:04.0
        Sub System Id                                  : 0x12A210DE
        GPU Link Info
            PCIe Generation
                Max                                    : 3
                Current                                : 1
                Device Current                         : 1
                Device Max                             : 3
                Host Max                               : N/A
            Link Width
                Max                                    : 16x
                Current                                : 16x
        Bridge Chip
            Type                                       : N/A
            Firmware                                   : N/A
        Replays Since Reset                            : 0
        Replay Number Rollovers                        : 0
        Tx Throughput                                  : 488 KB/s
        Rx Throughput                                  : 341 KB/s
        Atomic Caps Outbound                           : N/A
        Atomic Caps Inbound                            : N/A
    Fan Speed                                          : N/A
    Performance State                                  : P8
    Clocks Event Reasons
        Idle                                           : Active
        Applications Clocks Setting                    : Not Active
        SW Power Cap                                   : Not Active
        HW Slowdown                                    : Not Active
            HW Thermal Slowdown                        : Not Active
            HW Power Brake Slowdown                    : Not Active
        Sync Boost                                     : Not Active
        SW Thermal Slowdown                            : Not Active
        Display Clock Setting                          : Not Active
    Clocks Event Reasons Counters
        SW Power Capping                               : 0 us
        Sync Boost                                     : 0 us
        SW Thermal Slowdown                            : 0 us
        HW Thermal Slowdown                            : 0 us
        HW Power Braking                               : 0 us
    Sparse Operation Mode                              : N/A
    FB Memory Usage
        Total                                          : 15360 MiB
        Reserved                                       : 449 MiB
        Used                                           : 0 MiB
        Free                                           : 14912 MiB
    BAR1 Memory Usage
        Total                                          : 256 MiB
        Used                                           : 2 MiB
        Free                                           : 254 MiB
    Conf Compute Protected Memory Usage
        Total                                          : 0 MiB
        Used                                           : 0 MiB
        Free                                           : 0 MiB
    Compute Mode                                       : Default
    Utilization
        GPU                                            : 0 %
        Memory                                         : 0 %
        Encoder                                        : 0 %
        Decoder                                        : 0 %
        JPEG                                           : 0 %
        OFA                                            : 0 %
    Encoder Stats
        Active Sessions                                : 0
        Average FPS                                    : 0
        Average Latency                                : 0
    FBC Stats
        Active Sessions                                : 0
        Average FPS                                    : 0
        Average Latency                                : 0
    DRAM Encryption Mode
        Current                                        : N/A
        Pending                                        : N/A
    ECC Mode
        Current                                        : Enabled
        Pending                                        : Enabled
    ECC Errors
        Volatile
            SRAM Correctable                           : 0
            SRAM Uncorrectable                         : 0
            DRAM Correctable                           : 0
            DRAM Uncorrectable                         : 0
        Aggregate
            SRAM Correctable                           : 0
            SRAM Uncorrectable                         : 0
            DRAM Correctable                           : 0
            DRAM Uncorrectable                         : 0
    Retired Pages
        Single Bit ECC                                 : 0
        Double Bit ECC                                 : 0
        Pending Page Blacklist                         : No
    Remapped Rows                                      : N/A
    Temperature
        GPU Current Temp                               : 36 C
        GPU T.Limit Temp                               : N/A
        GPU Shutdown Temp                              : 96 C
        GPU Slowdown Temp                              : 93 C
        GPU Max Operating Temp                         : 85 C
        GPU Target Temperature                         : N/A
        Memory Current Temp                            : N/A
        Memory Max Operating Temp                      : N/A
    GPU Power Readings
        Average Power Draw                             : N/A
        Instantaneous Power Draw                       : 13.72 W
        Current Power Limit                            : 70.00 W
        Requested Power Limit                          : 70.00 W
        Default Power Limit                            : 70.00 W
        Min Power Limit                                : 60.00 W
        Max Power Limit                                : 70.00 W
    GPU Memory Power Readings 
        Average Power Draw                             : N/A
        Instantaneous Power Draw                       : N/A
    Module Power Readings
        Average Power Draw                             : N/A
        Instantaneous Power Draw                       : N/A
        Current Power Limit                            : N/A
        Requested Power Limit                          : N/A
        Default Power Limit                            : N/A
        Min Power Limit                                : N/A
        Max Power Limit                                : N/A
    Power Smoothing                                    : N/A
    Workload Power Profiles
        Requested Profiles                             : N/A
        Enforced Profiles                              : N/A
    Clocks
        Graphics                                       : 300 MHz
        SM                                             : 300 MHz
        Memory                                         : 405 MHz
        Video                                          : 540 MHz
    Applications Clocks
        Graphics                                       : 585 MHz
        Memory                                         : 5001 MHz
    Default Applications Clocks
        Graphics                                       : 585 MHz
        Memory                                         : 5001 MHz
    Deferred Clocks
        Memory                                         : N/A
    Max Clocks
        Graphics                                       : 1590 MHz
        SM                                             : 1590 MHz
        Memory                                         : 5001 MHz
        Video                                          : 1470 MHz
    Max Customer Boost Clocks
        Graphics                                       : 1590 MHz
    Clock Policy
        Auto Boost                                     : N/A
        Auto Boost Default                             : N/A
    Fabric
        State                                          : N/A
        Status                                         : N/A
        CliqueId                                       : N/A
        ClusterUUID                                    : N/A
        Health
            Summary                                    : N/A
            Bandwidth                                  : N/A
            Route Recovery in progress                 : N/A
            Route Unhealthy                            : N/A
            Access Timeout Recovery                    : N/A
            Incorrect Configuration                    : N/A
            Partition Assigned                         : N/A
    Processes                                          : None
    Capabilities
        EGM                                            : disabled

GPU 00000000:00:05.0
    Product Name                                       : Tesla T4
    Product Brand                                      : NVIDIA
    Product Architecture                               : Turing
    Display Mode                                       : Requested functionality has been deprecated
    Display Attached                                   : Yes
    Display Active                                     : Disabled
    Persistence Mode                                   : Disabled
    Addressing Mode                                    : None
    MIG Mode
        Current                                        : N/A
        Pending                                        : N/A
    Accounting Mode                                    : Disabled
    Accounting Mode Buffer Size                        : 4000
    Driver Model
        Current                                        : N/A
        Pending                                        : N/A
    Serial Number                                      : 1561920023453
    GPU UUID                                           : GPU-727636e6-78e6-e20f-c327-173afd55f385
    GPU PDI                                            : 0x9943a74c153bcae4
    Minor Number                                       : 1
    VBIOS Version                                      : 90.04.A7.00.01
    MultiGPU Board                                     : No
    Board ID                                           : 0x5
    Board Part Number                                  : 900-2G183-6300-T00
    GPU Part Number                                    : 1EB8-895-A1
    FRU Part Number                                    : N/A
    Platform Info
        Chassis Serial Number                          : N/A
        Slot Number                                    : N/A
        Tray Index                                     : N/A
        Host ID                                        : N/A
        Peer Type                                      : N/A
        Module Id                                      : 1
        GPU Fabric GUID                                : N/A
    Inforom Version
        Image Version                                  : G183.0200.00.02
        OEM Object                                     : 1.1
        ECC Object                                     : 5.0
        Power Management Object                        : N/A
    Inforom BBX Object Flush
        Latest Timestamp                               : N/A
        Latest Duration                                : N/A
    GPU Operation Mode
        Current                                        : N/A
        Pending                                        : N/A
    GPU C2C Mode                                       : N/A
    GPU Virtualization Mode
        Virtualization Mode                            : Pass-Through
        Host VGPU Mode                                 : N/A
        vGPU Heterogeneous Mode                        : N/A
    GPU Recovery Action                                : None
    GSP Firmware Version                               : 580.178.04
    IBMNPU
        Relaxed Ordering Mode                          : N/A
    PCI
        Bus                                            : 0x00
        Device                                         : 0x05
        Domain                                         : 0x0000
        Base Classcode                                 : 0x3
        Sub Classcode                                  : 0x2
        Device Id                                      : 0x1EB810DE
        Bus Id                                         : 00000000:00:05.0
        Sub System Id                                  : 0x12A210DE
        GPU Link Info
            PCIe Generation
                Max                                    : 3
                Current                                : 1
                Device Current                         : 1
                Device Max                             : 3
                Host Max                               : N/A
            Link Width
                Max                                    : 16x
                Current                                : 16x
        Bridge Chip
            Type                                       : N/A
            Firmware                                   : N/A
        Replays Since Reset                            : 0
        Replay Number Rollovers                        : 0
        Tx Throughput                                  : 439 KB/s
        Rx Throughput                                  : 341 KB/s
        Atomic Caps Outbound                           : N/A
        Atomic Caps Inbound                            : N/A
    Fan Speed                                          : N/A
    Performance State                                  : P8
    Clocks Event Reasons
        Idle                                           : Active
        Applications Clocks Setting                    : Not Active
        SW Power Cap                                   : Not Active
        HW Slowdown                                    : Not Active
            HW Thermal Slowdown                        : Not Active
            HW Power Brake Slowdown                    : Not Active
        Sync Boost                                     : Not Active
        SW Thermal Slowdown                            : Not Active
        Display Clock Setting                          : Not Active
    Clocks Event Reasons Counters
        SW Power Capping                               : 0 us
        Sync Boost                                     : 0 us
        SW Thermal Slowdown                            : 0 us
        HW Thermal Slowdown                            : 0 us
        HW Power Braking                               : 0 us
    Sparse Operation Mode                              : N/A
    FB Memory Usage
        Total                                          : 15360 MiB
        Reserved                                       : 449 MiB
        Used                                           : 0 MiB
        Free                                           : 14912 MiB
    BAR1 Memory Usage
        Total                                          : 256 MiB
        Used                                           : 2 MiB
        Free                                           : 254 MiB
    Conf Compute Protected Memory Usage
        Total                                          : 0 MiB
        Used                                           : 0 MiB
        Free                                           : 0 MiB
    Compute Mode                                       : Default
    Utilization
        GPU                                            : 0 %
        Memory                                         : 0 %
        Encoder                                        : 0 %
        Decoder                                        : 0 %
        JPEG                                           : 0 %
        OFA                                            : 0 %
    Encoder Stats
        Active Sessions                                : 0
        Average FPS                                    : 0
        Average Latency                                : 0
    FBC Stats
        Active Sessions                                : 0
        Average FPS                                    : 0
        Average Latency                                : 0
    DRAM Encryption Mode
        Current                                        : N/A
        Pending                                        : N/A
    ECC Mode
        Current                                        : Enabled
        Pending                                        : Enabled
    ECC Errors
        Volatile
            SRAM Correctable                           : 0
            SRAM Uncorrectable                         : 0
            DRAM Correctable                           : 0
            DRAM Uncorrectable                         : 0
        Aggregate
            SRAM Correctable                           : 0
            SRAM Uncorrectable                         : 0
            DRAM Correctable                           : 0
            DRAM Uncorrectable                         : 0
    Retired Pages
        Single Bit ECC                                 : 0
        Double Bit ECC                                 : 0
        Pending Page Blacklist                         : No
    Remapped Rows                                      : N/A
    Temperature
        GPU Current Temp                               : 39 C
        GPU T.Limit Temp                               : N/A
        GPU Shutdown Temp                              : 96 C
        GPU Slowdown Temp                              : 93 C
        GPU Max Operating Temp                         : 85 C
        GPU Target Temperature                         : N/A
        Memory Current Temp                            : N/A
        Memory Max Operating Temp                      : N/A
    GPU Power Readings
        Average Power Draw                             : N/A
        Instantaneous Power Draw                       : 10.66 W
        Current Power Limit                            : 70.00 W
        Requested Power Limit                          : 70.00 W
        Default Power Limit                            : 70.00 W
        Min Power Limit                                : 60.00 W
        Max Power Limit                                : 70.00 W
    GPU Memory Power Readings 
        Average Power Draw                             : N/A
        Instantaneous Power Draw                       : N/A
    Module Power Readings
        Average Power Draw                             : N/A
        Instantaneous Power Draw                       : N/A
        Current Power Limit                            : N/A
        Requested Power Limit                          : N/A
        Default Power Limit                            : N/A
        Min Power Limit                                : N/A
        Max Power Limit                                : N/A
    Power Smoothing                                    : N/A
    Workload Power Profiles
        Requested Profiles                             : N/A
        Enforced Profiles                              : N/A
    Clocks
        Graphics                                       : 300 MHz
        SM                                             : 300 MHz
        Memory                                         : 405 MHz
        Video                                          : 540 MHz
    Applications Clocks
        Graphics                                       : 585 MHz
        Memory                                         : 5001 MHz
    Default Applications Clocks
        Graphics                                       : 585 MHz
        Memory                                         : 5001 MHz
    Deferred Clocks
        Memory                                         : N/A
    Max Clocks
        Graphics                                       : 1590 MHz
        SM                                             : 1590 MHz
        Memory                                         : 5001 MHz
        Video                                          : 1470 MHz
    Max Customer Boost Clocks
        Graphics                                       : 1590 MHz
    Clock Policy
        Auto Boost                                     : N/A
        Auto Boost Default                             : N/A
    Fabric
        State                                          : N/A
        Status                                         : N/A
        CliqueId                                       : N/A
        ClusterUUID                                    : N/A
        Health
            Summary                                    : N/A
            Bandwidth                                  : N/A
            Route Recovery in progress                 : N/A
            Route Unhealthy                            : N/A
            Access Timeout Recovery                    : N/A
            Incorrect Configuration                    : N/A
            Partition Assigned                         : N/A
    Processes                                          : None
    Capabilities
        EGM                                            : disabled

```

L'architecture du GPU Tesla T4 est Turing.

# Question 3

On exécute `!nvidia-smi topo -m` et on obtient par exemple :

```powershell
	GPU0	GPU1	CPU Affinity	NUMA Affinity	GPU NUMA ID
GPU0	 X 	PHB	0-3	0		N/A
GPU1	PHB	 X 	0-3	0		N/A

Legend:

  X    = Self
  SYS  = Connection traversing PCIe as well as the SMP interconnect between NUMA nodes (e.g., QPI/UPI)
  NODE = Connection traversing PCIe as well as the interconnect between PCIe Host Bridges within a NUMA node
  PHB  = Connection traversing PCIe as well as a PCIe Host Bridge (typically the CPU)
  PXB  = Connection traversing multiple PCIe bridges (without traversing the PCIe Host Bridge)
  PIX  = Connection traversing at most a single PCIe bridge
  NV#  = Connection traversing a bonded set of # NVLinks
```

Topologie :
* Mono-GPU : Seul `GPU0` est présent (liaison `X` pour *Self*). Il n'y a pas de liaisons inter-GPU (NVLink ou commutateurs PCIe).
* Affinité CPU : Le GPU est associé aux cœurs CPU 0-1.
* Affinité NUMA : Le GPU est connecté au nœud NUMA 0, ce qui permet de savoir quel nœud mémoire utiliser pour minimiser la latence d'accès RAM-GPU.

# Question 4

Après compilation avec `nvcc` et exécution de `deviceQuery`, on obtient les caractéristiques principales suivantes pour le Tesla T4 :

* 40 multiprocesseurs de flux (*streaming multiprocessors*, SM) ;
* 64 cœurs CUDA par SM, soit `40 * 64 = 2560` cœurs CUDA au total ;
* fréquence maximale du GPU : environ `1590 MHz` (soit `1,59 GHz`) ;
* mémoire globale : `15360 MiB` ;
* capacité de calcul : `7.5` ;
* taille d'un warp : `32` threads.

Les principales limites concernant l'organisation des threads sont :

* au maximum `1024` threads par bloc ;
* dimensions maximales d'un bloc : `(1024, 1024, 64)`, avec la contrainte que le produit des dimensions soit inférieur ou égal à `1024` ;
* dimensions maximales d'une grille : `(2147483647, 65535, 65535)` ;
* au maximum `1024` threads résidents par multiprocesseur.

# Question 5

Pour une grille 2D, l'indice global d'un bloc peut être calculé en linéarisant les coordonnées de `blockIdx` :

```cpp
int bloc1 = blockIdx.y * gridDim.x + blockIdx.x;
```

`blockIdx.x` et `blockIdx.y` sont les coordonnées du bloc dans la grille et `gridDim.x` est le nombre de blocs dans la direction x.

# Question 6

Pour une grille 3D, l'indice global d'un bloc est (après factorisation) :

```cpp
int bloc2 = blockIdx.x + gridDim.x * (blockIdx.y + gridDim.y * blockIdx.z);
```

Cette formule parcourt d'abord les blocs selon x, puis selon y, puis selon z.

# Question 7

Pour un bloc 3D, le nombre total de threads est le produit de ses trois dimensions :

```cpp
int size = blockDim.x * blockDim.y * blockDim.z;
```

# Question 8

L'indice linéaire d'un thread dans un bloc 3D est (après factorisation) :

```cpp
int th = threadIdx.x + blockDim.x * (threadIdx.y + blockDim.y * threadIdx.z);
```

# Question 9

L'indice global d'un thread dans une grille 3D composée de blocs 3D s'obtient en combinant l'indice du bloc et celui du thread. Une écriture directe est :

```cpp
int x = blockIdx.x * blockDim.x + threadIdx.x;
int y = blockIdx.y * blockDim.y + threadIdx.y;
int z = blockIdx.z * blockDim.z + threadIdx.z;

int tailleX = gridDim.x * blockDim.x;
int tailleY = gridDim.y * blockDim.y;
int indiceGlobal = x + tailleX * (y + tailleY * z);
```

En réutilisant les résultats des questions précédentes, on peut aussi écrire la forme factorisée :

```cpp
int indiceGlobal = bloc2 * size + th;
```

où `bloc2` est l'indice linéaire du bloc, `size` le nombre de threads par bloc et `th` l'indice du thread dans son bloc.

On peut aussi écrire directement :

```cpp
int indiceGlobal = (blockIdx.x * blockDim.x + threadIdx.x)
                 + gridDim.x * blockDim.x
                   * ((blockIdx.y * blockDim.y + threadIdx.y)
                   + gridDim.y * blockDim.y
                     * (blockIdx.z * blockDim.z + threadIdx.z));
```

# Question 10

La partie exécutée sur l'hôte (CPU) comprend :

* l'allocation et l'initialisation des tableaux `h_a`, `h_b` et `h_c` ;
* l'allocation de la mémoire du device avec `cudaMalloc` ;
* les copies des données avec `cudaMemcpy` ;
* la configuration de la grille et des blocs ;
* le lancement du kernel ;
* la copie du résultat vers l'hôte et la libération de la mémoire.

La fonction `kernel` est exécutée sur le GPU, car elle est déclarée avec `__global__`. Chaque thread du GPU calcule une composante du résultat.

# Question 11

Le programme calcule l'addition composante par composante de deux vecteurs de `N = 1000` doubles :

```cpp
c[i] = a[i] + b[i];
```

Les valeurs initialisées sont :

```cpp
a[i] = 1. / (1. + i);
b[i] = (i - 1.) / (i + 1.);
```

Ainsi, le résultat mathématique est :

```cpp
c[i] = 1. / (1. + i) + (i - 1.) / (i + 1.);
```

# Question 12

Le bloc contient `64` threads :

```cpp
dim3 dimBlock(64, 1, 1);
```

Le nombre de blocs est calculé par :

```cpp
(N + dimBlock.x - 1) / dimBlock.x
```

Avec `N = 1000`, cela donne `ceil(1000 / 64) = 16` blocs. Le lancement contient donc `16 * 64 = 1024` threads au total. Les `24` threads supplémentaires ne calculent rien, car le kernel vérifie `i < N`.

# Question 13

Voici une émulation CPU du programme CUDA. Elle conserve la séparation entre l'hôte et le kernel, utilise de nouveaux tableaux pour le calcul, copie les données avant et après le kernel et reproduit la grille de `16` blocs de `64` threads.

```cpp
#include <cmath>
#include <cstdlib>
#include <iostream>

void kernel_cpu(const double *a, const double *b, double *c,
               int N, int nombreBlocs, int threadsParBloc)
{
    for (int blockIdx = 0; blockIdx < nombreBlocs; ++blockIdx)
    {
        for (int threadIdx = 0; threadIdx < threadsParBloc; ++threadIdx)
        {
            int i = blockIdx * threadsParBloc + threadIdx;

            if (i < N)
            {
                c[i] = a[i] + b[i];
            }
        }
    }
}

int main()
{
    const int N = 1000;
    const int threadsParBloc = 64;
    const int nombreBlocs = (N + threadsParBloc - 1) / threadsParBloc;

    double *h_a = new double[N];
    double *h_b = new double[N];
    double *h_c = new double[N];
    double *d_a = new double[N];
    double *d_b = new double[N];
    double *d_c = new double[N];

    for (int i = 0; i < N; ++i)
    {
        h_a[i] = 1. / (1. + i);
        h_b[i] = (i - 1.) / (i + 1.);
    }

    // Copie hote vers une memoire dediee au kernel CPU.
    for (int i = 0; i < N; ++i)
    {
        d_a[i] = h_a[i];
        d_b[i] = h_b[i];
    }

    kernel_cpu(d_a, d_b, d_c, N, nombreBlocs, threadsParBloc);

    // Copie du resultat vers la memoire de l'hote.
    for (int i = 0; i < N; ++i)
    {
        h_c[i] = d_c[i];
    }

    std::cout << "c[0] = " << h_c[0] << '\n';
    std::cout << "c[999] = " << h_c[999] << '\n';

    delete[] h_a;
    delete[] h_b;
    delete[] h_c;
    delete[] d_a;
    delete[] d_b;
    delete[] d_c;

    return 0;
}
```
