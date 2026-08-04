import java.util.Scanner;
public class Main {
    public static void main(String[] args) {
        Scanner teclado = new Scanner(System.in);
        System.out.println("N = ?");
        int n = teclado.nextInt();
        int[] num = new int[n];
        int men=0;

        //preenchimento de um vetor
        for (int i = 0; i < n; i++ ){
            System.out.println("Numero: ");
            num[i] = teclado.nextInt();
        }
        for (int i=0; i<n; i++){
            int t = num[i];
            System.out.println("vet em: "+i+" é: "+t);
        }
        //ver o menor e colocar num 2º vetor
        int[] dnum = new int[n];
        for (int i=0; i<n; i++){
            for (int j=0; j<n; j++){
                if(j==0 && num[j]!=0){
                    men = num[j];
                } else if (num[j]<men && num[j]!=0) {
                    men = num[j];
                }
                num[i]=0;

            }
            dnum[i] = men;
            men = 100;


        }
        for (int i=0; i<n; i++){
            int t = dnum[i];
            System.out.println("vet em: "+i+" é: "+t);
        }
    }
}
