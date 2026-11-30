/**
 */
package Java;

import org.eclipse.emf.ecore.EObject;

/**
 * <!-- begin-user-doc -->
 * A representation of the model object '<em><b>Import Declaration</b></em>'.
 * <!-- end-user-doc -->
 *
 * <p>
 * The following features are supported:
 * </p>
 * <ul>
 *   <li>{@link Java.ImportDeclaration#getImportedName <em>Imported Name</em>}</li>
 *   <li>{@link Java.ImportDeclaration#isIsStatic <em>Is Static</em>}</li>
 *   <li>{@link Java.ImportDeclaration#isIsOnDemand <em>Is On Demand</em>}</li>
 * </ul>
 *
 * @see Java.JavaPackage#getImportDeclaration()
 * @model
 * @generated
 */
public interface ImportDeclaration extends EObject {
	/**
	 * Returns the value of the '<em><b>Imported Name</b></em>' attribute.
	 * <!-- begin-user-doc -->
	 * <!-- end-user-doc -->
	 * <!-- begin-model-doc -->
	 * Fully qualified name of the imported type or static member; for on-demand imports the name ends with '.*'.
	 * <!-- end-model-doc -->
	 * @return the value of the '<em>Imported Name</em>' attribute.
	 * @see #setImportedName(String)
	 * @see Java.JavaPackage#getImportDeclaration_ImportedName()
	 * @model
	 * @generated
	 */
	String getImportedName();

	/**
	 * Sets the value of the '{@link Java.ImportDeclaration#getImportedName <em>Imported Name</em>}' attribute.
	 * <!-- begin-user-doc -->
	 * <!-- end-user-doc -->
	 * @param value the new value of the '<em>Imported Name</em>' attribute.
	 * @see #getImportedName()
	 * @generated
	 */
	void setImportedName(String value);

	/**
	 * Returns the value of the '<em><b>Is Static</b></em>' attribute.
	 * The default value is <code>"false"</code>.
	 * <!-- begin-user-doc -->
	 * <!-- end-user-doc -->
	 * @return the value of the '<em>Is Static</em>' attribute.
	 * @see #setIsStatic(boolean)
	 * @see Java.JavaPackage#getImportDeclaration_IsStatic()
	 * @model default="false"
	 * @generated
	 */
	boolean isIsStatic();

	/**
	 * Sets the value of the '{@link Java.ImportDeclaration#isIsStatic <em>Is Static</em>}' attribute.
	 * <!-- begin-user-doc -->
	 * <!-- end-user-doc -->
	 * @param value the new value of the '<em>Is Static</em>' attribute.
	 * @see #isIsStatic()
	 * @generated
	 */
	void setIsStatic(boolean value);

	/**
	 * Returns the value of the '<em><b>Is On Demand</b></em>' attribute.
	 * The default value is <code>"false"</code>.
	 * <!-- begin-user-doc -->
	 * <!-- end-user-doc -->
	 * @return the value of the '<em>Is On Demand</em>' attribute.
	 * @see #setIsOnDemand(boolean)
	 * @see Java.JavaPackage#getImportDeclaration_IsOnDemand()
	 * @model default="false"
	 * @generated
	 */
	boolean isIsOnDemand();

	/**
	 * Sets the value of the '{@link Java.ImportDeclaration#isIsOnDemand <em>Is On Demand</em>}' attribute.
	 * <!-- begin-user-doc -->
	 * <!-- end-user-doc -->
	 * @param value the new value of the '<em>Is On Demand</em>' attribute.
	 * @see #isIsOnDemand()
	 * @generated
	 */
	void setIsOnDemand(boolean value);

} // ImportDeclaration
